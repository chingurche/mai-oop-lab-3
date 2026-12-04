package user;

import order.Order;
import warehouse.WarehouseNetwork;

public class UserNetworkProxy {
    private WarehouseNetwork warehouseNetwork;

    public UserNetworkProxy(WarehouseNetwork warehouseNetwork) {
        setWarehouseNetwork(warehouseNetwork);
    }

    public void sendOrder(Order order) {
        warehouseNetwork.receiveOrder(order);
    }

    private void setWarehouseNetwork(WarehouseNetwork warehouseNetwork) {
        this.warehouseNetwork = warehouseNetwork;
    }
}
