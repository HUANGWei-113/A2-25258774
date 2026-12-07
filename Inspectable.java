/**
 * A reusable contract for anything a member of staff can inspect.
 *
 * <p>The contract only describes inspection: recording the outcome, reporting
 * the current status, and being closed while an inspection is under way. It
 * deliberately contains nothing about running an attraction, because a
 * restroom (and later a car park or first-aid station) must honour the same
 * contract as a ride without sharing a common ancestor with it.</p>
 */
public interface Inspectable {

    /**
     * Closes the item so it cannot be used until the inspection finishes.
     */
    void startInspection();

    /**
     * Records the outcome of the inspection and reopens the item.
     *
     * @param result the inspector's written result
     */
    void finishInspection(String result);

    /**
     * @return true while the item is closed for an inspection
     */
    boolean isUnderInspection();

    /**
     * @return the result recorded by the most recent inspection, or null
     */
    String getLastInspectionResult();

    /**
     * @return the identifier of the item
     */
    String getId();
}