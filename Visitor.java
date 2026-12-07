/**
 * A park visitor who queues for and takes part in attractions.
 *
 * <p>Implements {@link Comparable} so visitors can be ordered by age directly.
 * {@code equals} and {@code hashCode} use the ID, so two visitor objects with
 * the same ID are treated as the same person. This supports the duplicate check
 * in an attraction's history and the de-duplicating set in {@link Park}.</p>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    private final String ticketType;

    /**
     * Overloaded constructor: uses a sensible default ticket type when the
     * caller does not supply one.
     */
    public Visitor(int id, String name, int age) {
        this(id, name, age, "DAY_PASS");
    }

    public Visitor(int id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.ticketType = ticketType;
    }

    public String getTicketType() {
        return ticketType;
    }

    /**
     * Natural ordering: younger visitors come first.
     */
    @Override
    public int compareTo(Visitor other) {
        if (this.getAge() < other.getAge()) {
            return -1;
        }
        if (this.getAge() > other.getAge()) {
            return 1;
        }
        return 0;
    }

    /**
     * Two visitors are the same person when they have the same ID.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) obj;
        return this.getId() == other.getId();
    }

    @Override
    public int hashCode() {
        return getId();
    }

    @Override
    public String toString() {
        return "Visitor: " + getName() + " (ID: " + getId() + ", age: " + getAge()
                + ", ticket: " + ticketType + ")";
    }
}