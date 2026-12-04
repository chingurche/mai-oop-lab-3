import location.Location;
import manufacturer.Manufacturer;
import manufacturer.PurchaseRequest;
import order.Order;
import product.Product;
import product.data.Amount;
import product.data.ProductData;
import simulation.Simulation;
import user.User;
import user.UserNetworkProxy;
import wallet.Wallet;
import warehouse.Warehouse;
import warehouse.WarehouseNetwork;
import worker.Courier;
import worker.Picker;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Product> products = List.of(
                new Product(new ProductData("МакЭндЧиз", new Amount(310, "г"), "с куриными стрипсами")),
                new Product(new ProductData("Батат фри", new Amount(120, "г"), "")),
                new Product(new ProductData("Бамбл кофе", new Amount(400, "мл"), "")),
                new Product(new ProductData("Бумага подарочная", new Amount(1, "шт."), "100x70 см"))
        );

        Manufacturer manufacturer = new Manufacturer();
        manufacturer.addProduct(products.get(0), 100, 329);
        manufacturer.addProduct(products.get(1), 100, 159);
        manufacturer.addProduct(products.get(2), 100, 229);
        manufacturer.addProduct(products.get(3), 100, 299);

        WarehouseNetwork network = new WarehouseNetwork(new Wallet(100_000), new Simulation(8 * 3600));
        Warehouse warehouse = new Warehouse(new Location(20, 20), network.getWallet(), 8 * 3600, 22 * 3600);
        warehouse.addPicker(new Picker("Сборщик-1"));
        warehouse.addPicker(new Picker("Сборщик-2"));
        warehouse.addCourier(new Courier("Курьер-1", 0.10, 1));
        warehouse.addCourier(new Courier("Курьер-2", 0.05, 2));
        network.addWarehouse(warehouse);

        for (Picker picker : warehouse.getPickers()) picker.startShift(network.getSimulation(), 8);
        for (Courier courier : warehouse.getCouriers()) courier.startShift(network.getSimulation(), 8);

        warehouse.sendPurchaseRequest(manufacturer, new PurchaseRequest(products.get(0), 29));
        warehouse.sendPurchaseRequest(manufacturer, new PurchaseRequest(products.get(2), 10));

        Order order = new Order(new Location(35, 40));
        order.getOrderItemList().addItem(products.get(0), 2);
        order.getOrderItemList().addItem(products.get(2), 1);
        User user = new User(order);
        user.setProxy(new UserNetworkProxy(network));

        user.sendOrder(true);
        network.runUntil(8 * 3600 + 5 * 60);
        System.out.println("\nРаботники в 08:05:\n" + warehouse.workersStatus(network.getSimulation().now()));
        network.run();

        System.out.println("\nИтоговый статус заказа: " + order.getStatus());
        System.out.println("Ожидаемая доставка (секунды от начала дня): " + order.getExpectedDeliveryTime());
        System.out.println("\nСостояние работников:\n" + warehouse.workersStatus(network.getSimulation().now()));
        System.out.printf("Баланс склада: %.2f руб.%n", network.getWallet().getBalance());
        for (Picker picker : warehouse.getPickers())
            System.out.printf("Заработок %s: %.2f руб.%n", picker.getName(), picker.getNetPayment());
        for (Courier courier : warehouse.getCouriers())
            System.out.printf("Заработок %s: %.2f руб. (штрафы: %.2f руб.)%n",
                    courier.getName(), courier.getNetPayment(), courier.getFines());
    }
}
