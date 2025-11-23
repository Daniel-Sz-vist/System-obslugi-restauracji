package restaurant;

import java.util.*;

public class Order {
    private static int NEXT_ORDER_ID = 1;
    private final int id;
    private final Customer customer;
    private final List<OrderItem> items = new ArrayList<>();
    private Table table; // <-- nowe pole (przypisany stolik)

    public Order(Customer customer) {
        this.id = NEXT_ORDER_ID++;
        this.customer = customer;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void addItem(MenuItem item, int qty) {
        items.add(new OrderItem(item, qty));
    }

    public double getTotal() {
        double sum = 0;
        for (OrderItem it : items) {
            sum += it.getTotal();
        }
        return sum;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // --- nowe metody stolika ---
    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        this.table = table;
    }

    @Override
    public String toString() {
        String tableInfo = (table != null) ? ("stolik=" + table.getNumber()) : "brak stolika";
        return "Order{id=" + id +
                ", customer=" + customer.getName() +
                ", total=" + getTotal() +
                ", " + tableInfo + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order)) return false;
        Order order = (Order) o;
        return id == order.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
