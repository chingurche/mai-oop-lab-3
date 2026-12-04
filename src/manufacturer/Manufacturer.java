package manufacturer;

import stock.Stock;
import stock.StockHolder;
import wallet.Wallet;

public class Manufacturer extends StockHolder {
    private final Wallet wallet = new Wallet(0);

    public int receivePurchaseRequest(PurchaseRequest offer, Wallet otherWallet) throws Exception {
        Stock stock = findStockOf(offer.getProduct());

        if (stock == null) {
            throw new Exception("stock not found");
        }

        int targetQuantity = offer.getQuantity();
        if (stock.getQuantity() < offer.getQuantity()) {
            targetQuantity = stock.getQuantity();
        }

        if (targetQuantity == 0) return 0;

        // атомарно бы
        otherWallet.transfer(wallet, targetQuantity * stock.getPricePerUnit());
        stock.decreaseQuantity(targetQuantity);

        return targetQuantity;
    }

    public float getWalletBalance() {
        return wallet.getBalance();
    }
}
