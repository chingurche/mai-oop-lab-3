package user;

import order.Order;
import warehouse.WarehouseNetwork;

public class UserNetworkProxy {
    private final WarehouseNetwork warehouseNetwork;
    public UserNetworkProxy(WarehouseNetwork warehouseNetwork) {
        if (warehouseNetwork == null) throw new IllegalArgumentException("Сеть складов обязательна");
        this.warehouseNetwork = warehouseNetwork;
    }
    public void sendOrder(Order order, boolean acceptPartial) { warehouseNetwork.receiveOrder(order, acceptPartial); }
}
