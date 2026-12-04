import location.Location;
import manufacturer.Manufacturer;
import manufacturer.PurchaseRequest;
import order.Order;
import order.OrderItem;
import order.OrderItemList;
import product.Product;
import product.data.Amount;
import product.data.ProductData;
import user.User;
import wallet.Wallet;
import warehouse.Warehouse;
import warehouse.WarehouseNetwork;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        /* Объявляем продукты */
        /* Можно улучшить - добавить id и по нему искать в db */
        List<Product> productList = List.of(
                new Product(new ProductData("МакЭндЧиз", new Amount(310, "г"), "с куриными стрипсами")),
                new Product(new ProductData("Батат фри", new Amount(120, "г"), "")),
                new Product(new ProductData("Бамбл кофе", new Amount(400, "мл"), "")),
                new Product(new ProductData("Бумага подарочная", new Amount(1, "шт."), "100x70 см"))
        );

        /* Настраиваем поставщика */
        Manufacturer manufacturer = new Manufacturer();

        manufacturer.addProduct(productList.get(0), 100, 429-100);
        manufacturer.addProduct(productList.get(1), 100, 259-100);
        manufacturer.addProduct(productList.get(2), 1,   329-100);
        manufacturer.addProduct(productList.get(3), 100, 399-100);

        /* Настраиваем сеть складов */
        WarehouseNetwork warehouseNetwork = new WarehouseNetwork(new Wallet(10_000));

        warehouseNetwork.buildNewWarehouse(new Location(20, 20));
        Warehouse warehouse = warehouseNetwork.getWarehouse(0);

        /* Закупаем у поставщика */
        PurchaseRequest purchaseRequest1 = new PurchaseRequest(productList.get(0), 29);
        warehouse.sendPurchaseRequest(manufacturer, purchaseRequest1);
        PurchaseRequest purchaseRequest2 = new PurchaseRequest(productList.get(2), 10);
        warehouse.sendPurchaseRequest(manufacturer, purchaseRequest2);
        //System.out.printf("Баланс поставщика: %.2f\n", manufacturer.getWalletBalance());

        /* Объявляем пользователя и составляем заказ */
        User user = new User();

        OrderItemList orderList = user.getOrder().getOrderItemList();
        orderList.addOneItem(productList.get(0));
        orderList.addOneItem(productList.get(2));

        
    }
}
