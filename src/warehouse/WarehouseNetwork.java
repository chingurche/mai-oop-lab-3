package warehouse;

import order.Order;
import order.OrderItem;
import simulation.Simulation;
import stock.Stock;
import wallet.Wallet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WarehouseNetwork {
    private final List<Warehouse> warehouses = new ArrayList<>();
    private final Wallet wallet;
    private final Simulation simulation;

    public WarehouseNetwork(Wallet wallet, Simulation simulation) {
        if (wallet == null || simulation == null) throw new IllegalArgumentException();
        this.wallet = wallet; this.simulation = simulation;
    }

    public void addWarehouse(Warehouse warehouse) { if (warehouse == null) throw new IllegalArgumentException(); warehouses.add(warehouse); }

    public void receiveOrder(Order order, boolean acceptPartial) {
        if (order == null || order.getOrderItemList().isEmpty()) throw new IllegalArgumentException("Пустой заказ");

        Warehouse best = null;
        long bestFinish = Long.MAX_VALUE;

        for (Warehouse warehouse : warehouses) {
            if (!warehouse.hasAllItems(order) && !acceptPartial) continue;
            if (!warehouse.hasAllItems(order)) continue;
            long finish = warehouse.estimateFinish(order, simulation.now());
            if (finish < bestFinish) { bestFinish = finish; best = warehouse; }
        }

        if (best == null && acceptPartial) {
            for (Warehouse warehouse : warehouses) {
                int available = 0;
                for (OrderItem item : order.getOrderItemList().getItems()) {
                    Stock stock = warehouse.findStockOf(item.getProduct());
                    if (stock != null) available += Math.min(stock.getQuantity(), item.getQuantity());
                }
                if (available == 0) continue;
                Order copy = order;
                long finish = warehouse.estimateFinish(copy, simulation.now());
                if (finish < bestFinish) { bestFinish = finish; best = warehouse; }
            }
            if (best != null) best.removeUnavailableItems(order);
        }

        if (best == null || order.getOrderItemList().isEmpty() || bestFinish == Long.MAX_VALUE) {
            order.setStatus(Order.Status.CANCELLED);
            System.out.println("Не удалось найти работающий склад с товарами и свободными работниками");
            return;
        }

        System.out.printf("Сеть выбрала склад. Ожидаемая доставка: %s%n", simulation.formatTime(bestFinish));
        
        best.processOrder(order, simulation);
    }
    public void run() { simulation.run(); }
    public void runUntil(long timeSeconds) { simulation.runUntil(timeSeconds); }

    public Warehouse getWarehouse(int index) { return warehouses.get(index); }
    public List<Warehouse> getWarehouses() { return Collections.unmodifiableList(warehouses); }
    public Simulation getSimulation() { return simulation; }
    public Wallet getWallet() { return wallet; }
}
