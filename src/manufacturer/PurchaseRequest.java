package manufacturer;

import product.Product;

public class PurchaseRequest {
    private Product product;
    private int quantity;

    public PurchaseRequest(Product product, int quantity) {
        setProduct(product);
        setQuantity(quantity);
    }

    private void setProduct(Product product) {
        this.product = product;
    }
    private void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }
    public int getQuantity() {
        return quantity;
    }
}
