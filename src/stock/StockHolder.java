package stock;

import product.Product;

import java.util.ArrayList;
import java.util.List;

public abstract class StockHolder {
    protected final List<Stock> stockList = new ArrayList<>();

    public Stock findStockOf(Product product) {
        return stockList.stream()
                .filter(p -> p.getSample() == product)
                .findFirst()
                .orElse(null);
    }

    public void addProduct(Product product, int quantity, float pricePerUnit) {
        Stock stock = findStockOf(product);

        if (stock == null) {
            stock = new Stock(product, pricePerUnit);
            stockList.add(stock);
        }

        stock.increaseQuantity(quantity);
    }
}
