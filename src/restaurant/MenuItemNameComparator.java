package restaurant;


import java.util.Comparator;


public class MenuItemNameComparator implements Comparator<MenuItem> {
    @Override
    public int compare(MenuItem a, MenuItem b) {
        return a.getName().compareToIgnoreCase(b.getName());
    }
}