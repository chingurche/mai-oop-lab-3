package order;

import product.Product;

import java.util.ArrayList;
import java.util.List;

public class OrderItemList {
    private List<OrderItem> data;

    public OrderItemList() {
        data = new ArrayList<>();
    }

    public void addOneItem(Product product) {
        OrderItem item = data
                .stream()
                .filter(oi -> oi.getProduct() == product)
                .findFirst()
                .orElse(null);

        if (item == null) {
            item = new OrderItem(product);
            data.add(item);
        }

        item.addOne();
    }

    public void removeOneItem(Product product) throws Exception {
        OrderItem item = data
                .stream()
                .filter(oi -> oi.getProduct() == product)
                .findFirst()
                .orElse(null);

        if (item == null) {
            throw new Exception("there is no such Product in OrderItemList");
        }

        try {
            item.removeOne();
        } catch (Exception e) {
            data.remove(item);
        }
    }
}
