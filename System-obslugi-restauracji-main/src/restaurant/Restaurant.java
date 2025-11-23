package restaurant;

import java.util.*;

public class Restaurant {
    // arrays required by spec
    private MenuItem[] menuArray = new MenuItem[10]; // array #1
    private Table[] tablesArray = new Table[5]; // array #2
    private Order[] ordersArray = new Order[20]; // array #3

    private List<MenuItem> menu = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();
    private Map<Integer, Table> tableMap = new HashMap<>();

    private List<Person> staff = new ArrayList<>();

    public static final String NAME = "Pizzeria Senza Ananas";

    public Restaurant() {
    }

    public void initSampleData() {
        // fill menu (also into array)
        menu.add(new FoodItem("Margherita", 15.0, true));
        menu.add(new FoodItem("Marinara", 25.0, false));
        menu.add(new DrinkItem("Neapolitana", 5.0, false));
        menu.add(new DrinkItem("Diavola", 12.0, true));

        // put into array (some elements left null intentionally)
        for (int i = 0; i < menu.size(); i++) {
            menuArray[i] = menu.get(i);
        }

        // tables
        for (int i = 0; i < tablesArray.length; i++) {
            tablesArray[i] = new Table(i + 1);
            tableMap.put(i + 1, tablesArray[i]);
        }

        // staff
        Waiter w1 = new Waiter("Jan");
        Waiter w2 = new Waiter("Anna");
        Chef c1 = new Chef("Marek");
        staff.add(w1);
        staff.add(w2);
        staff.add(c1);

        // ensure at least 2 objects of each class
        Customer cust1 = new Customer("Ala", 10);
        Customer cust2 = new Customer("Ola", 5);

        // create two orders
        Order o1 = new Order(cust1);
        o1.addItem(menu.get(0), 2);
        o1.addItem(menu.get(2), 1);

        Order o2 = new Order(cust2);
        o2.addItem(menu.get(1), 1);
        o2.addItem(menu.get(3), 2);

        orders.add(o1);
        orders.add(o2);

        // put orders in ordersArray
        for (int i = 0; i < orders.size(); i++) {
            ordersArray[i] = orders.get(i);
        }

        // demonstrate upcasting & downcasting
        Person p = w1; // upcast Waiter -> Person
        if (p instanceof Waiter) {
            Waiter downcasted = (Waiter) p; // downcasting
            downcasted.serve(o1);
        }
    }

    // used by ConsoleUI
    public void showMenuItems() {
        System.out.println("Karta pizzy:");
        for (int i = 0; i < menuArray.length; i++) {
            if (menuArray[i] != null) System.out.println(menuArray[i].getId() + ". " + menuArray[i]);
        }
    }

    public void showTables() {
        System.out.println("Stoliki:");
        for (Table t : tablesArray) {
            System.out.println(t);
        }
    }

    // createOrder MUST be public because UI calls it
    public Order createOrder(Customer customer, List<Integer> menuIds) throws InvalidOrderException {
        if (menuIds == null || menuIds.isEmpty()) throw new InvalidOrderException("Brak pozycji w zamówieniu");
        Order order = new Order(customer);
        for (int id : menuIds) {
            MenuItem found = findMenuItemById(id);
            if (found == null) throw new InvalidOrderException("Nie znaleziono pozycji: " + id);
            order.addItem(found, 1);
        }
        return order;
    }

    private MenuItem findMenuItemById(int id) {
        for (MenuItem m : menu) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    // placeOrder musi być public i dostępny dla ConsoleUI
    public void placeOrder(Order order) {
        orders.add(order);
        // add to array using first free slot
        for (int i = 0; i < ordersArray.length; i++) {
            if (ordersArray[i] == null) {
                ordersArray[i] = order;
                break;
            }
        }
        // give loyalty points
        Customer cust = order.getCustomer();
        if (cust != null) {
            cust.addPoints((int) order.getTotal());
        }
        // Assign to a waiter (simple round-robin)
        for (Person p : staff) {
            if (p instanceof Waiter) {
                ((Waiter) p).serve(order);
                break;
            }
        }
    }

    // assign table to order
    public void assignTableToOrder(Order order, int tableNumber) throws InvalidOrderException {
        Table table = tableMap.get(tableNumber);
        if (table == null) throw new InvalidOrderException("Nie istnieje stolik: " + tableNumber);
        if (table.getStatus() != TableStatus.FREE) throw new InvalidOrderException("Stolik zajęty lub zarezerwowany");
        table.setStatus(TableStatus.OCCUPIED);
        order.setTable(table);
        System.out.println("Stolik " + tableNumber + " przypisany do zamówienia " + order.getId());
    }

    // cancel order
    public void cancelOrder(Order order) {
        orders.remove(order);
        // remove from array
        for (int i = 0; i < ordersArray.length; i++) {
            if (ordersArray[i] != null && ordersArray[i].equals(order)) {
                ordersArray[i] = null;
            }
        }
        // free table
        Table table = order.getTable();
        if (table != null) table.setStatus(TableStatus.FREE);
        System.out.println("Zamówienie " + order.getId() + " zostało anulowane.");
    }

    // getter for orders (needed in ConsoleUI for cancel)
    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    // wyszukaj pierwszy wolny stolik - ZNAJDUJE SIĘ TUTAJ (wewnątrz klasy)
    public int findFirstFreeTableNumber() {
        for (Table t : tablesArray) {
            if (t != null && t.getStatus() == TableStatus.FREE) {
                return t.getNumber();
            }
        }
        return -1; // brak wolnych stolików
    }

    // sortowanie po cenie (Comparable)
    public void sortMenuByPrice() {
        ArrayList<MenuItem> copy = new ArrayList<>(menu);
        Collections.sort(copy); // uses Comparable (price)
        System.out.println("Karta posortowana wg ceny:");
        for (MenuItem m : copy) System.out.println(m);
    }

    // sortowanie po nazwie (Comparator)
    public void sortMenuByName() {
        ArrayList<MenuItem> copy = new ArrayList<>(menu);
        Collections.sort(copy, new MenuItemNameComparator()); // uses Comparator
        System.out.println("Karta posortowana wg nazwy:");
        for (MenuItem m : copy) System.out.println(m);
    }
}
