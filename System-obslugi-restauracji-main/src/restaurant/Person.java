package restaurant;


public abstract class Person {
    private String name; // encapsulation


    public Person(String name) {
        this.name = name;
    }


    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }


    public abstract String getRole(); // abstract method #1


    @Override
    public String toString() {
        return "Person{name='" + name + "'}";
    }
}