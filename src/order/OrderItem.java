package order;

import product.Product;

public class OrderItem {
    private final Product product;
    private int quantity;

    public OrderItem(Product product) {
        if (product == null) throw new IllegalArgumentException("Товар не может быть null");
        this.product = product;
    }

    public void addOne() { quantity++; }
    public void removeOne() {
        if (quantity <= 0) throw new IllegalStateException("Количество уже равно нулю");
        quantity--;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
}
