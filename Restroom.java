/**
 * A park restroom.
 *
 * <p>A restroom is a facility, not an attraction, and it shares no common
 * ancestor with {@link Ride}. It still has to be inspected, so it implements
 * the same {@link Inspectable} contract. This is how one reusable contract is
 * shared by otherwise unrelated types.</p>
 */
public class Restroom implements Inspectable {

    private final String id;
    private final String location;
    private boolean underInspection;
    private String lastInspectionResult;

    public Restroom(String id, String location) {
        this.id = id;
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public void startInspection() {
        underInspection = true;
        System.out.println("[Inspection] Restroom " + id + " (" + location
                + ") is now CLOSED for inspection.");
    }

    @Override
    public void finishInspection(String result) {
        this.lastInspectionResult = result;
        underInspection = false;
        System.out.println("[Inspection] Restroom " + id + " has reopened after inspection.");
    }

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    @Override
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Restroom: " + location + " (ID: " + id
                + ", currently closed: " + underInspection + ")";
    }
}