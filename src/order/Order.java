package order;

import location.Location;

public class Order {
    private Location location;
    private OrderItemList orderItemList = new OrderItemList();

    public Order(Location location) {
        setLocation(location);
        setOrderItemList(new OrderItemList());
    }

    private void setLocation(Location location) {
        this.location = location;
    }
    private void setOrderItemList(OrderItemList orderItemList) {
        this.orderItemList = orderItemList;
    }

    public Location getLocation() {
        return location;
    }
    public OrderItemList getOrderItemList() {
        return orderItemList;
    }
}
