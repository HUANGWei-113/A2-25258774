import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract superclass of every attraction (rides and shows).
 *
 * <p>All shared state and behaviour is written once here: the identifier, the
 * name, the waiting line, the served history, the operator, the batch size and
 * the cycle counter. The class is abstract so nobody can create a "generic
 * attraction" that is none of the specific kinds.</p>
 *
 * <p>Collection choices:</p>
 * <ul>
 *   <li>{@code waitingQueue} is a {@link LinkedList} used as a {@link Queue}:
 *       strict first-in-first-out order with no fixed capacity.</li>
 *   <li>{@code servedHistory} is an {@link ArrayList}: the same visitor may
 *       legitimately appear more than once and the list is easy to traverse.</li>
 * </ul>
 */
public abstract class Attraction {

    private static int counter = 1;

    private String id;
    private final String name;
    private final Queue<Visitor> waitingQueue;
    private final List<Visitor> servedHistory;
    private final int batchSize;
    private Staff operator;
    private int runCount;
    private boolean closedForInspection;

    /**
     * @param typePrefix prefix used to build the identifier, e.g. RIDE or SHOW
     * @param name       display name, must not be blank
     * @param batchSize  maximum visitors served in one cycle, must be positive
     */
    protected Attraction(String typePrefix, String name, int batchSize) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive: " + batchSize);
        }
        this.name = name;
        this.batchSize = batchSize;
        this.id = typePrefix + "-" + String.format("%03d", counter);
        counter++;
        this.waitingQueue = new LinkedList<Visitor>();
        this.servedHistory = new ArrayList<Visitor>();
    }

    /**
     * Template method for one cycle.
     *
     * <p>The superclass fixes the order of checks and the logging. Each subclass
     * only answers whether a cycle may start and, if not, why.</p>
     *
     * @return the number of visitors served in this cycle
     */
    public final int runCycle() {
        if (operator == null) {
            System.out.println("[Cycle] " + name + " cannot run: no operator assigned.");
            return 0;
        }
        if (closedForInspection) {
            System.out.println("[Cycle] " + name + " cannot run: closed for inspection.");
            return 0;
        }
        if (!canStartRun()) {
            System.out.println("[Cycle] " + name + " cannot run: " + rejectionReason());
            return 0;
        }

        List<Visitor> served = new ArrayList<Visitor>();
        while (served.size() < batchSize && !waitingQueue.isEmpty()) {
            Visitor visitor = waitingQueue.poll();
            servedHistory.add(visitor);
            served.add(visitor);
        }
        runCount++;
        System.out.println("[Cycle] " + name + " completed cycle #" + runCount
                + ", serving " + served.size() + " visitor(s): " + served);
        return served.size();
    }

    /**
     * @return true when this kind of attraction is allowed to start a cycle
     */
    protected abstract boolean canStartRun();

    /**
     * @return a short explanation used when a cycle cannot start
     */
    protected abstract String rejectionReason();

    /**
     * @return the kind label used when the attraction is printed
     */
    protected abstract String getTypeName();

    // ---------------------------------------------------------------
    // Operator
    // ---------------------------------------------------------------

    /**
     * Assigns the member of staff who operates this attraction.
     *
     * @param staff the operator, must not be null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Operator must not be null.");
        }
        this.operator = staff;
        System.out.println("[Attraction] " + name + " is now operated by "
                + staff.getName() + " (" + staff.getJobTitle() + ").");
    }

    /**
     * Removes the current operator, if there is one.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[Attraction] " + name + " has no operator to remove.");
            return;
        }
        System.out.println("[Attraction] " + operator.getName() + " has been removed from " + name + ".");
        this.operator = null;
    }

    public Staff getOperator() {
        return operator;
    }

    // ---------------------------------------------------------------
    // Waiting line (Part 3)
    // ---------------------------------------------------------------

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining the line, must not be null
     */
    public void addToQueue(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }
        waitingQueue.offer(visitor);
        System.out.println("[Queue] " + visitor.getName() + " joined the line for " + name
                + " (waiting: " + waitingQueue.size() + ").");
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor, or null when the line is empty
     */
    public Visitor pollNextVisitor() {
        Visitor next = waitingQueue.poll();
        if (next == null) {
            System.out.println("[Queue] " + name + " has no visitor waiting to serve.");
        } else {
            System.out.println("[Queue] " + next.getName() + " is next to be served at " + name + ".");
        }
        return next;
    }

    /**
     * Prints every waiting visitor in the order they joined.
     */
    public void printQueue() {
        System.out.println("[Queue] Waiting line for " + name + " (" + waitingQueue.size() + "):");
        if (waitingQueue.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor v : waitingQueue) {
            System.out.println("  " + position + ". " + v);
            position++;
        }
    }

    // ---------------------------------------------------------------
    // Visit history (Part 4)
    // ---------------------------------------------------------------

    /**
     * Records that this attraction served the given visitor.
     *
     * @param visitor the visitor who was served, must not be null
     */
    public void addToHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }
        servedHistory.add(visitor);
        System.out.println("[History] " + visitor.getName() + " recorded as served at " + name + ".");
    }

    /**
     * @param visitor the visitor to look for
     * @return true when the visitor already appears in the history
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && servedHistory.contains(visitor);
    }

    public int getHistoryCount() {
        return servedHistory.size();
    }

    /**
     * Prints the history in the order visitors were served.
     */
    public void printHistory() {
        System.out.println("[History] Served history for " + name + " (" + servedHistory.size() + "):");
        printList(servedHistory);
    }

    /**
     * Prints the history ordered by age.
     *
     * <p>This reuses the natural ordering that {@link Visitor} already
     * implements with {@link Comparable} in Part 1.</p>
     */
    public void printHistoryByAge() {
        List<Visitor> ordered = new ArrayList<Visitor>(servedHistory);
        Collections.sort(ordered);
        System.out.println("[History] " + name + " ordered by age:");
        printList(ordered);
    }

    /**
     * Prints the history ordered by a second, age-independent rule:
     * name first, then ticket type, then age to settle a full tie.
     */
    public void printHistoryBySecondOrder() {
        List<Visitor> ordered = new ArrayList<Visitor>(servedHistory);
        Collections.sort(ordered, new Comparator<Visitor>() {
            @Override
            public int compare(Visitor first, Visitor second) {
                int byName = first.getName().compareTo(second.getName());
                if (byName != 0) {
                    return byName;
                }
                int byTicket = first.getTicketType().compareTo(second.getTicketType());
                if (byTicket != 0) {
                    return byTicket;
                }
                if (first.getAge() < second.getAge()) {
                    return -1;
                }
                if (first.getAge() > second.getAge()) {
                    return 1;
                }
                return 0;
            }
        });
        System.out.println("[History] " + name + " ordered by name, then ticket type:");
        printList(ordered);
    }

    /**
     * Prints a list of visitors as a numbered list.
     *
     * @param list the visitors to print
     */
    private void printList(List<Visitor> list) {
        if (list.isEmpty()) {
            System.out.println("  (no visitors recorded)");
            return;
        }
        int position = 1;
        for (Visitor v : list) {
            System.out.println("  " + position + ". " + v);
            position++;
        }
    }

    // ---------------------------------------------------------------
    // Inspection closed state (delegated to by Ride through Inspectable)
    // ---------------------------------------------------------------

    /**
     * @param closed true to close the attraction for an inspection
     */
    protected void setClosedForInspection(boolean closed) {
        this.closedForInspection = closed;
    }

    /**
     * @return true while the attraction is closed for an inspection
     */
    protected boolean isClosedForInspection() {
        return closedForInspection;
    }

    // ---------------------------------------------------------------
    // Accessors (Part 6 and Part 7 need to read this state)
    // ---------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public int getRunCount() {
        return runCount;
    }

    /**
     * Restores the cycle counter when a park is loaded back (Part 7).
     *
     * @param count the counter value read from the backup file
     */
    protected void restoreRunCount(int count) {
        this.runCount = count;
    }

    /**
     * Restores the identifier stored in the backup file (Part 7), so that a
     * restored attraction keeps the same ID and can still be looked up.
     *
     * @param id the identifier read from the backup file
     */
    protected void restoreId(String id) {
        this.id = id;
    }

    public Queue<Visitor> getWaitingQueue() {
        return waitingQueue;
    }

    public List<Visitor> getServedHistory() {
        return servedHistory;
    }

    @Override
    public String toString() {
        return getTypeName() + ": " + name
                + " (ID: " + id + ", capacity: " + batchSize + " visitors per cycle"
                + ", cycles run: " + runCount + ", waiting: " + waitingQueue.size()
                + ", served: " + servedHistory.size() + ")";
    }
}