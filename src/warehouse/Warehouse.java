package warehouse;

import location.Location;
import manufacturer.Manufacturer;
import manufacturer.PurchaseRequest;
import stock.StockHolder;
import wallet.Wallet;

public class Warehouse extends StockHolder {
    private final Location location;
    private final Wallet wallet;

    public Warehouse(Location location, Wallet wallet) {
        this.location = location;
        this.wallet = wallet;
    }

    public void sendPurchaseRequest(Manufacturer manufacturer, PurchaseRequest offer) {
        int bought; // подразумевается, что если товаров у поставщика меньше то все равно берем все
        try {
            bought = manufacturer.receivePurchaseRequest(offer, wallet);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.printf(
                "Было успешно куплено %d шт. товара: %s %s %s%n",
                bought,
                offer.getProduct().getData().getName(),
                offer.getProduct().getData().getAmount(),
                offer.getProduct().getData().getDescription()
        );

        float newPrice = manufacturer.findStockOf(offer.getProduct()).getPricePerUnit() + 100;
        addProduct(offer.getProduct(), bought, newPrice);
    }
}
