package restaurant;


import java.util.Scanner;


public class RestaurantApp {
    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI(new Scanner(System.in));
        ui.start();
    }
}