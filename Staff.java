/**
 * A member of park staff. Staff operate attractions and carry out safety
 * inspections on anything that can be inspected.
 */
public class Staff extends Person {

    private final String jobTitle;

    public Staff(int id, String name, int age, String jobTitle) {
        super(id, name, age);
        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Job title must not be blank.");
        }
        this.jobTitle = jobTitle;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Inspects anything that implements {@link Inspectable}.
     *
     * <p>The parameter type is the interface, not Ride, so a restroom (and later
     * a car park or first-aid station) can be passed in without any change to
     * this method.</p>
     *
     * @param target the item to inspect
     */
    public void performInspection(Inspectable target) {
        System.out.println("[Staff] " + getName() + " (" + jobTitle + ") begins inspection of "
                + target.getId());
        target.startInspection();

        String result = "Passed routine safety inspection";
        target.finishInspection(result);

        System.out.println("[Staff] Inspection finished; " + target.getId() + " has reopened.");
    }

    @Override
    public String toString() {
        return "Staff: " + getName() + " (ID: " + getId() + ", age: " + getAge()
                + ", role: " + jobTitle + ")";
    }
}