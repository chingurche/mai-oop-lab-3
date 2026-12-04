package order;

import product.Product;

public class OrderItem {
    private Product product;
    private int quantity = 0;

    public OrderItem(Product product) {
        setProduct(product);
    }

    private void setProduct(Product product) {
        this.product = product;
    }
    public void addOne() {
        this.quantity += 1;
    }
    public void removeOne() throws Exception {
        this.quantity -= 1;
        if (this.quantity <= 0) {
            throw new Exception("remove OrderItem from OrderItemList");
        }
    }

    public Product getProduct() {
        return product;
    }
    public int getQuantity() {
        return quantity;
    }
}
