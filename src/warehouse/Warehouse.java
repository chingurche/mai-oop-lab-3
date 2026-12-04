package warehouse;

import location.Location;
import manufacturer.Manufacturer;
import manufacturer.PurchaseRequest;
import order.Order;
import order.OrderItem;
import simulation.Simulation;
import stock.Stock;
import stock.StockHolder;
import worker.Courier;
import worker.Picker;
import worker.Worker;
import wallet.Wallet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Warehouse extends StockHolder {
    private final Location location;
    private final Wallet wallet;
    private final List<Picker> pickers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();
    private final long openingSeconds;
    private final long closingSeconds;

    public Warehouse(Location location, Wallet wallet) { this(location, wallet, 0, 86400); }
    public Warehouse(Location location, Wallet wallet, long openingSeconds, long closingSeconds) {
        if (location == null || wallet == null) throw new IllegalArgumentException("Склад требует координаты и кошелёк");
        if (openingSeconds < 0 || closingSeconds > 86400 || openingSeconds >= closingSeconds)
            throw new IllegalArgumentException("Некорректное расписание склада");
        this.location = location; this.wallet = wallet;
        this.openingSeconds = openingSeconds; this.closingSeconds = closingSeconds;
    }

    public void addPicker(Picker picker) { if (picker == null) throw new IllegalArgumentException(); pickers.add(picker); }
    public void addCourier(Courier courier) { if (courier == null) throw new IllegalArgumentException(); couriers.add(courier); }

    public List<Picker> getPickers() { return Collections.unmodifiableList(pickers); }
    public List<Courier> getCouriers() { return Collections.unmodifiableList(couriers); }

    public boolean isOpenAt(long time) {
        long dayTime = time % 86400;
        return dayTime >= openingSeconds && dayTime < closingSeconds;
    }
    public long nextOpeningTime(long time) {
        long dayStart = time - time % 86400;
        long dayTime = time % 86400;
        if (dayTime < openingSeconds) return dayStart + openingSeconds;
        if (dayTime >= closingSeconds) return dayStart + 86400 + openingSeconds;
        return time;
    }
    public long closingTimeAt(long time) { return time - time % 86400 + closingSeconds; }

    public void sendPurchaseRequest(Manufacturer manufacturer, PurchaseRequest offer) {
        Stock supplierStock = manufacturer.findStockOf(offer.getProduct());
        if (supplierStock == null) { System.out.println("У поставщика нет такого товара"); return; }

        int bought;
        try { bought = manufacturer.receivePurchaseRequest(offer, wallet); }
        catch (Exception e) { System.out.println(e.getMessage()); return; }
        if (bought == 0) return;

        float newPrice = supplierStock.getPricePerUnit() + 100;
        addProduct(offer.getProduct(), bought, newPrice);
        System.out.printf("Склад закупил %d шт. товара: %s%n", bought, offer.getProduct().getData().getName());
    }

    public boolean hasAllItems(Order order) {
        for (OrderItem item : order.getOrderItemList().getItems()) {
            Stock stock = findStockOf(item.getProduct());
            if (stock == null || stock.getQuantity() < item.getQuantity()) return false;
        }
        return true;
    }

    public int removeUnavailableItems(Order order) {
        int removed = 0;
        for (OrderItem item : new ArrayList<>(order.getOrderItemList().getItems())) {
            Stock stock = findStockOf(item.getProduct());
            int available = stock == null ? 0 : stock.getQuantity();
            int missing = Math.max(0, item.getQuantity() - available);
            for (int i = 0; i < missing; i++) order.getOrderItemList().removeOneItem(item.getProduct());
            removed += missing;
        }
        return removed;
    }

    public void reserveStock(Order order) {
        for (OrderItem item : order.getOrderItemList().getItems())
            findStockOf(item.getProduct()).decreaseQuantity(item.getQuantity());
    }
    public long estimateWorkSeconds(Order order) {
        return (long)order.getOrderItemList().getTotalQuantity() * Picker.SECONDS_PER_ITEM;
    }

    public Picker findPicker(long now, long duration) {
        return pickers.stream().filter(p -> p.canReserve(now, duration))
                .min((a,b) -> Long.compare(Math.max(now,a.getAvailableAt()), Math.max(now,b.getAvailableAt()))).orElse(null);
    }
    public Courier findCourier(long now, long duration) {
        return couriers.stream().filter(c -> c.canReserve(now, duration))
                .min((a,b) -> Long.compare(Math.max(now,a.getAvailableAt()), Math.max(now,b.getAvailableAt()))).orElse(null);
    }

    public long estimateFinish(Order order, long now) {
        long openAt = nextOpeningTime(now);
        long pickDuration = estimateWorkSeconds(order);
        Picker picker = findPicker(openAt, pickDuration);
        if (picker == null) return Long.MAX_VALUE;

        long pickStart = Math.max(openAt, picker.getAvailableAt());
        long pickFinish = pickStart + pickDuration;

        long deliveryDuration = 120 + (long)Math.ceil(Location.distanceBetween(location, order.getLocation()) * Courier.SECONDS_PER_DISTANCE_UNIT);
        Courier courier = findCourier(pickFinish, deliveryDuration);
        if (courier == null) return Long.MAX_VALUE;

        long courierStart = Math.max(pickFinish, courier.getAvailableAt());

        return courierStart + deliveryDuration;
    }

    public void processOrder(Order order, Simulation simulation) {
        long now = simulation.now();
        long openAt = nextOpeningTime(now);
        if (openAt != now) System.out.printf("Склад закрыт; заказ ожидает открытия до %s%n", simulation.formatTime(openAt));

        long pickDuration = estimateWorkSeconds(order);
        Picker picker = findPicker(openAt, pickDuration);
        if (picker == null) { order.setStatus(Order.Status.CANCELLED); System.out.println("Нет сборщика на подходящей смене: заказ отменён"); return; }

        long pickStart = picker.reserve(openAt, pickDuration);
        long pickFinish = pickStart + pickDuration;
        Courier courier = findCourier(pickFinish, 120 + (long)Math.ceil(Location.distanceBetween(location, order.getLocation()) * Courier.SECONDS_PER_DISTANCE_UNIT));
        if (courier == null) { order.setStatus(Order.Status.CANCELLED); System.out.println("Нет курьера на подходящей смене: заказ отменён"); return; }

        long outboundDuration = courier.deliverySeconds(location, order.getLocation());
        long returnDuration = courier.travelSeconds(order.getLocation(), location);
        long courierStart = courier.reserve(pickFinish, outboundDuration + returnDuration);
        long deliveredAt = courierStart + outboundDuration;
        if (deliveredAt > closingTimeAt(courierStart)) { order.setStatus(Order.Status.CANCELLED); System.out.println("Склад закроется до завершения доставки"); return; }

        order.setWarehouse(this);
        order.setExpectedDeliveryTime(deliveredAt);
        order.setStatus(Order.Status.ACCEPTED);
        reserveStock(order);
        System.out.printf("Заказ принят складом. Сборщик %s: %s–%s%n", picker.getName(), simulation.formatTime(pickStart), simulation.formatTime(pickFinish));

        order.setStatus(Order.Status.PICKING);
        simulation.schedule(pickFinish, () -> {
            order.setStatus(Order.Status.WAITING_FOR_COURIER);
            System.out.printf("%s: заказ собран, ожидание курьера %s%n", simulation.formatTime(simulation.now()), courier.getName());

            if (!courier.willShowUp()) {
                courier.fineForNoShow();
                courier.cancelReservation(simulation.now());
                System.out.printf("%s не явился. Штраф %.0f руб.%n", courier.getName(), courier.getFines());
                for (OrderItem item : order.getOrderItemList().getItems()) {
                    Stock stock = findStockOf(item.getProduct());
                    if (stock != null) stock.increaseQuantity(item.getQuantity());
                }
                order.setStatus(Order.Status.CANCELLED);
                return;
            }

            order.setStatus(Order.Status.DELIVERING);
            long travel = courier.travelSeconds(location, order.getLocation());
            System.out.printf("Курьер %s доставляет заказ: в пути %d сек.; вернётся на склад в %s%n",
                    courier.getName(), travel, simulation.formatTime(deliveredAt + travel));
            simulation.schedule(deliveredAt, () -> {
                order.setStatus(Order.Status.DELIVERED);
                System.out.printf("%s: заказ доставлен пользователю; курьер вернётся в %s%n",
                        simulation.formatTime(simulation.now()), simulation.formatTime(deliveredAt + travel));
            });
        });
    }

    public String workersStatus(long now) {
        StringBuilder result = new StringBuilder();
        for (Worker worker : pickers) result.append(worker.status(now)).append('\n');
        for (Worker worker : couriers) result.append(worker.status(now)).append('\n');
        return result.toString();
    }
}
