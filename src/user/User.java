package user;

import order.Order;

public class User {
    private UserNetworkProxy proxy;
    private Order order;

    public User() {

    }

    public void sendOrder() {
        proxy.sendOrder(order);
    }

    public void setProxy(UserNetworkProxy proxy) {
        this.proxy = proxy;
    }
    private void setOrder(Order order) {
        this.order = order;
    }

    public UserNetworkProxy getProxy() {
        return proxy;
    }

    public Order getOrder() {
        return order;
    }
}
