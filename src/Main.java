import manufacturer.Manufacturer;
import manufacturer.PurchaseRequest;
import product.Product;
import product.data.Amount;
import product.data.ProductData;
import wallet.Wallet;
import warehouse.Warehouse;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Product> productList = List.of(
                new Product(new ProductData("МакЭндЧиз", new Amount(310, "г"), "с куриными стрипсами")),
                new Product(new ProductData("Батат фри", new Amount(120, "г"), "")),
                new Product(new ProductData("Бамбл кофе", new Amount(400, "мл"), "")),
                new Product(new ProductData("Бумага подарочная", new Amount(1, "шт."), "100x70 см"))
        );

        Manufacturer manufacturer = new Manufacturer();

        manufacturer.addProduct(productList.get(0), 100, 429-100);
        manufacturer.addProduct(productList.get(1), 100, 259-100);
        manufacturer.addProduct(productList.get(2), 1,   329-100);
        manufacturer.addProduct(productList.get(3), 100, 399-100);

        Warehouse warehouse = new Warehouse(new Wallet(10_000));
        PurchaseRequest purchaseRequest1 = new PurchaseRequest(productList.get(0), 29);
        warehouse.sendPurchaseRequest(manufacturer, purchaseRequest1);
        PurchaseRequest purchaseRequest2 = new PurchaseRequest(productList.get(2), 10);
        warehouse.sendPurchaseRequest(manufacturer, purchaseRequest2);
        System.out.printf("Баланс поставщика: %.2f\n", manufacturer.getWalletBalance());
    }
}
