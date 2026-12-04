package warehouse;

import location.Location;
import order.Order;
import wallet.Wallet;

import java.util.ArrayList;
import java.util.List;

public class WarehouseNetwork {
    private List<Warehouse> warehouses;
    private final Wallet wallet;

    public WarehouseNetwork(Wallet wallet) {
        this.wallet = wallet;
        warehouses = new ArrayList<>();
    }

    public void buildNewWarehouse(Location location) {
        Warehouse warehouse = new Warehouse(location, wallet);

        warehouses.add(warehouse);
    }

    public Warehouse getWarehouse(int index) {
        return warehouses.get(index);
    }

    public void receiveOrder(Order order) {

    }
}
