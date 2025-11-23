package restaurant;


import java.util.Arrays;


public class Utilities {
    public static void printBanner(String text) {
        System.out.println("=== " + text + " ===");
    }


    // generic method
    public static <T> void printArray(T[] arr) {
        System.out.println("[" + String.join(", ", Arrays.stream(arr).map(Object::toString).toArray(String[]::new)) + "]");
    }


    // generic utility: find first non-null
    public static <T> T findFirstNonNull(T[] arr) {
        for (T t : arr) {
            if (t != null) return t;
        }
        return null;
    }
}