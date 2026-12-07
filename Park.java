import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole park: every attraction and every visitor admitted today.
 *
 * <p>Collection choices:</p>
 * <ul>
 *   <li>{@code attractions} is a {@link HashMap} keyed by attraction ID, so any
 *       single attraction is retrieved in one step instead of a search.</li>
 *   <li>{@code distinctVisitors} is a {@link HashSet}: a visitor who comes back
 *       several times is counted once. De-duplication relies on
 *       {@link Visitor#equals(Object)} and {@link Visitor#hashCode()}.</li>
 * </ul>
 */
public class Park {

    private final Map<String, Attraction> attractions = new HashMap<String, Attraction>();
    private final Set<Visitor> distinctVisitors = new HashSet<Visitor>();
    private int totalServed;

    /**
     * Adds an attraction to the park.
     *
     * @param attraction the attraction to register, must not be null
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Attraction must not be null.");
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[Park] Registered attraction " + attraction.getId() + ": "
                + attraction.getName() + ".");
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * @param id the identifier to look for
     * @return the matching attraction, or null when no attraction has that ID
     */
    public Attraction findById(String id) {
        Attraction attraction = attractions.get(id);
        if (attraction == null) {
            System.out.println("[Park] No attraction found with ID " + id + ".");
        } else {
            System.out.println("[Park] Looked up attraction " + id + ": " + attraction.getName() + ".");
        }
        return attraction;
    }

    /**
     * Records that the park admitted this visitor. Adding the same visitor
     * twice has no effect, because the set de-duplicates by ID.
     *
     * @param visitor the visitor to record
     */
    public void recordVisitor(Visitor visitor) {
        if (visitor != null) {
            distinctVisitors.add(visitor);
        }
    }

    /**
     * Adds to the park-wide total of visitors served.
     *
     * @param count the number of visitors served
     */
    public void addServed(int count) {
        this.totalServed += count;
    }

    /**
     * Prints the number of seats each attraction has served. The same visitor
     * attending twice counts as two seats.
     */
    public void printServedCountPerAttraction() {
        System.out.println("[Park] Seats served per attraction:");
        for (Attraction a : attractions.values()) {
            System.out.println("  " + a.getId() + " " + a.getName() + ": "
                    + a.getHistoryCount() + " seat(s)");
        }
    }

    /**
     * @return the number of different visitors admitted across the park
     */
    public int getDistinctVisitorCount() {
        return distinctVisitors.size();
    }

    /**
     * Prints the park-wide total of visitors served.
     */
    public void printTotalServed() {
        System.out.println("[Park] Total visitors served across the park: " + totalServed);
    }

    public Map<String, Attraction> getAttractions() {
        return attractions;
    }

    public Set<Visitor> getDistinctVisitors() {
        return distinctVisitors;
    }
}