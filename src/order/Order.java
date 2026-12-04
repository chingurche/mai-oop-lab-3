package order;

import location.Location;
import warehouse.Warehouse;

public class Order {
    public enum Status { CREATED, ACCEPTED, WAITING_FOR_PICKER, PICKING, WAITING_FOR_COURIER, DELIVERING, DELIVERED, CANCELLED }
    private final Location location;
    private final OrderItemList orderItemList = new OrderItemList();
    private Status status = Status.CREATED;
    private long expectedDeliveryTime = -1;
    private Warehouse warehouse;

    public Order(Location location) {
        if (location == null) throw new IllegalArgumentException("Адрес обязателен");
        this.location = location;
    }
    public Location getLocation() { return location; }
    public OrderItemList getOrderItemList() { return orderItemList; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    
    public long getExpectedDeliveryTime() { return expectedDeliveryTime; }
    public void setExpectedDeliveryTime(long value) { expectedDeliveryTime = value; }

    public Warehouse getWarehouse() { return warehouse; }
    public void setWarehouse(Warehouse warehouse) { this.warehouse = warehouse; }
}
