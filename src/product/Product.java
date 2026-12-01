package product;

import product.data.ProductData;
import stock.Stockable;

public class Product implements Stockable {
    private ProductData data;

    public Product(ProductData data) {
        setData(data);
    }

    private void setData(ProductData data) {
        this.data = data;
    }

    public ProductData getData() {
        return data;
    }
}
