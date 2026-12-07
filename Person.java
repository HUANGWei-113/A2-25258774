/**
 * Abstract superclass shared by both kinds of park people: staff and visitors.
 *
 * <p>Encapsulation: {@code id}, {@code name} and {@code age} are private and can
 * only be read through getters. Validation happens in the constructor so an
 * object can never be created in an invalid state.</p>
 */
public abstract class Person {

    private final int id;
    private final String name;
    private final int age;

    /**
     * @param id   identifier made of numbers only, must be positive
     * @param name display name, must not be blank
     * @param age  age in years, must be between 0 and 130
     */
    protected Person(int id, String name, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age is out of a valid range (0-130): " + age);
        }
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return name + " (ID: " + id + ", age: " + age + ")";
    }
}