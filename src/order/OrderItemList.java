package order;

import product.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderItemList {
    private final List<OrderItem> data = new ArrayList<>();
    public void addOneItem(Product product) {
        if (product == null) throw new IllegalArgumentException("Товар не может быть null");
        OrderItem item = data.stream().filter(oi -> oi.getProduct() == product).findFirst().orElse(null);
        if (item == null) { item = new OrderItem(product); data.add(item); }
        item.addOne();
    }

    public void addItem(Product product, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Количество должно быть положительным");
        for (int i = 0; i < quantity; i++) addOneItem(product);
    }
    public void removeOneItem(Product product) {
        OrderItem item = data.stream().filter(oi -> oi.getProduct() == product).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Товара нет в заказе"));
        item.removeOne();
        if (item.getQuantity() == 0) data.remove(item);
    }
    
    public List<OrderItem> getItems() { return Collections.unmodifiableList(data); }
    public int getTotalQuantity() { return data.stream().mapToInt(OrderItem::getQuantity).sum(); }
    public boolean isEmpty() { return data.isEmpty(); }
}
