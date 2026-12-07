/**
 * A show such as a live stage performance.
 *
 * <p>A show differs from a ride: it runs whenever it has an operator, whether
 * or not anyone is waiting, and an empty performance still counts as a cycle.
 * A show does not need a technical inspection, so it does not implement
 * {@link Inspectable}.</p>
 */
public class Show extends Attraction {

    public Show(String name, int batchSize) {
        super("SHOW", name, batchSize);
    }

    @Override
    protected boolean canStartRun() {
        return true;
    }

    @Override
    protected String rejectionReason() {
        return "no operator assigned";
    }

    @Override
    protected String getTypeName() {
        return "Show";
    }
}