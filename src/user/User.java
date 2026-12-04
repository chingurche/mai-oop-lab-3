package user;

import order.Order;

public class User {
    private UserNetworkProxy proxy;
    private Order order;
    public User(Order order) { setOrder(order); }

    public void sendOrder(boolean acceptPartial) {
        if (proxy == null) throw new IllegalStateException("Пользователь не подключён к сети складов");
        proxy.sendOrder(order, acceptPartial);
    }

    public void setProxy(UserNetworkProxy proxy) {
        if (proxy == null) throw new IllegalArgumentException("Proxy не может быть null");
        this.proxy = proxy;
    }
    private void setOrder(Order order) {
        if (order == null) throw new IllegalArgumentException("Заказ не может быть null");
        this.order = order;
    }

    public UserNetworkProxy getProxy() { return proxy; }
    public Order getOrder() { return order; }
}
