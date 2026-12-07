/**
 * A ride such as a roller coaster or a merry-go-round.
 *
 * <p>A ride only runs when it has an operator, at least one visitor waiting and
 * is not closed for an inspection; an empty line means no cycle.</p>
 *
 * <p>A ride also implements {@link Inspectable}, because rides must be
 * inspected for technical safety reasons. Inspection state is held in the
 * shared superclass, so the ride simply delegates to it.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private String lastInspectionResult;

    public Ride(String name, int batchSize) {
        super("RIDE", name, batchSize);
    }

    @Override
    protected boolean canStartRun() {
        return getWaitingQueue().size() > 0 && !isClosedForInspection();
    }

    @Override
    protected String rejectionReason() {
        return "nobody is waiting in line";
    }

    @Override
    protected String getTypeName() {
        return "Ride";
    }

    // ---------------------------------------------------------------
    // Inspectable contract
    // ---------------------------------------------------------------

    @Override
    public void startInspection() {
        setClosedForInspection(true);
        System.out.println("[Inspection] Ride " + getName() + " is now CLOSED for inspection.");
    }

    @Override
    public void finishInspection(String result) {
        this.lastInspectionResult = result;
        setClosedForInspection(false);
        System.out.println("[Inspection] Ride " + getName() + " has reopened after inspection.");
    }

    @Override
    public boolean isUnderInspection() {
        return isClosedForInspection();
    }

    @Override
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }

    // getId() is inherited from Attraction and already satisfies the contract.
}