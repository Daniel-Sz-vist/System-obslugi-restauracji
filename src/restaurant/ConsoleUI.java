package restaurant;

import java.util.*;

public class ConsoleUI implements UserInterface {
    private final Scanner scanner;
    private final Restaurant restaurant;
    private boolean running = true;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
        this.restaurant = new Restaurant();
        restaurant.initSampleData();
    }

    @Override
    public void start() {
        System.out.println("Witaj w systemie obsługi restauracji!");
        while (running) { // loop #1
            showMainMenu();

            // czytamy całą linię, ale bierzemy tylko pierwszy znak (bez konieczności wpisywania pełnego słowa)
            String raw = scanner.nextLine().trim();
            String choice = "";
            if (raw.length() > 0) {
                choice = String.valueOf(raw.charAt(0));
            }

            switch (choice) {
                case "1":
                    restaurant.showMenuItems();
                    break;
                case "2":
                    placeOrderFlow();
                    break;
                case "3":
                    restaurant.showTables();
                    break;
                case "4":
                    restaurant.sortMenuByPrice();
                    restaurant.sortMenuByName();
                    break;
                case "5":
                    cancelOrderFlow();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Nieznana opcja. Spróbuj ponownie.");
            }
        }
        System.out.println("Do widzenia!");
    }

    @Override
    public void showMainMenu() {
        System.out.println("--- MENU GŁÓWNE ---");
        System.out.println("1. Pokaż kartę dań");
        System.out.println("2. Złóż zamówienie");
        System.out.println("3. Pokaż stoliki");
        System.out.println("4. Pokaż sortowania karty dań");
        System.out.println("5. Anuluj zamówienie");
        System.out.println("0. Wyjście");
        System.out.print("Wybierz opcję: ");
    }

    private void placeOrderFlow() {
        try {
            System.out.print("Podaj nazwę klienta: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Gość";
            Customer customer = new Customer(name, 100);

            restaurant.showMenuItems();
            System.out.print("Wpisz id pozycji oddzielone przecinkami (np. 1,2) : ");
            String line = scanner.nextLine();

            String[] tokens = line.split(","); // array #1
            Utilities.printArray(tokens); // generic method usage

            List<Integer> ids = new ArrayList<>();
            for (String t : tokens) { // loop #2
                try {
                    ids.add(Integer.parseInt(t.trim()));
                } catch (NumberFormatException e) {
                    System.out.println("Pominięto nieprawidłowy numer: " + t);
                }
            }

            Order order = restaurant.createOrder(customer, ids);

            // wybór stolika: jeśli Enter -> przypisz pierwszy wolny stolik automatycznie
            restaurant.showTables();
            System.out.print("Wybierz numer stolika (wciśnij Enter, aby przypisać pierwszy wolny): ");
            String tableInput = scanner.nextLine().trim();
            if (!tableInput.isEmpty()) {
                try {
                    int tableNumber = Integer.parseInt(tableInput);
                    restaurant.assignTableToOrder(order, tableNumber);
                } catch (NumberFormatException nfe) {
                    System.out.println("Nieprawidłowy numer stolika. Zamówienie będzie bez stolika.");
                } catch (InvalidOrderException ioe) {
                    System.out.println("Nie można przypisać stolika: " + ioe.getMessage());
                }
            } else {
                int free = restaurant.findFirstFreeTableNumber();
                if (free > 0) {
                    try {
                        restaurant.assignTableToOrder(order, free);
                        System.out.println("Automatycznie przypisano stolik numer " + free + ".");
                    } catch (InvalidOrderException ioe) {
                        // powinno być rzadkie, ale obsłużmy
                        System.out.println("Nie udało się automatycznie przypisać stolika: " + ioe.getMessage());
                    }
                } else {
                    System.out.println("Brak wolnych stolików. Zamówienie będzie bez stolika.");
                }
            }

            restaurant.placeOrder(order);
            System.out.println("Zamówienie złożone: " + order);
        } catch (InvalidOrderException ex) {
            System.out.println("Błąd przy składaniu zamówienia: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("Nieoczekiwany błąd: " + ex.getMessage());
        }
    }

    private void cancelOrderFlow() {
        try {
            List<Order> current = restaurant.getOrders();
            if (current.isEmpty()) {
                System.out.println("Brak aktywnych zamówień do anulowania.");
                return;
            }

            System.out.println("Aktywne zamówienia:");
            for (Order o : current) {
                System.out.println(o.getId() + " - " + o);
            }

            System.out.print("Podaj ID zamówienia do anulowania: ");
            String line = scanner.nextLine().trim();
            int id;
            try {
                id = Integer.parseInt(line);
            } catch (NumberFormatException nfe) {
                System.out.println("Nieprawidłowe ID.");
                return;
            }

            Order found = null;
            for (Order o : current) {
                if (o.getId() == id) {
                    found = o;
                    break;
                }
            }

            if (found != null) {
                System.out.print("Czy na pewno anulować zamówienie " + found.getId() + " (T/N)? ");
                String confirm = scanner.nextLine().trim();
                if (confirm.length() > 0 && (confirm.equalsIgnoreCase("T") || confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("t") || confirm.equalsIgnoreCase("y"))) {
                    restaurant.cancelOrder(found);
                } else {
                    System.out.println("Anulowanie przerwane.");
                }
            } else {
                System.out.println("Nie znaleziono zamówienia o ID: " + id);
            }
        } catch (Exception ex) {
            System.out.println("Błąd podczas anulowania zamówienia: " + ex.getMessage());
        }
    }
}
