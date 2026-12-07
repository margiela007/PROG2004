import java.util.Objects;

/**
 * A park toilet.
 *
 * <p>A toilet is a facility, not an attraction, and shares no ancestor with
 * {@link Ride}. It can still be inspected by staff, which is exactly why
 * inspection is modelled as a separate {@link Inspectable} contract rather
 * than as behaviour inherited from {@code Attraction}.</p>
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;

    private boolean underInspection;
    private int inspectionCount;
    private String lastInspectionOutcome = "never inspected";

    /**
     * @param id   unique identifier of the facility
     * @param name display name, for example "Main Plaza Toilet"
     */
    public Toilet(String id, String name) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        if (this.id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        this.name = Objects.requireNonNull(name, "name must not be null");
        if (this.name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    /** @return how many inspections this toilet has had today. */
    public int getInspectionCount() {
        return inspectionCount;
    }

    /** @return the outcome of the most recent inspection. */
    public String getLastInspectionOutcome() {
        return lastInspectionOutcome;
    }

    @Override
    public void beginInspection(Staff inspector) {
        if (underInspection) {
            System.out.println("[INSPECTION] " + name + " is already being inspected");
            return;
        }
        underInspection = true;
        System.out.println("[INSPECTION] " + name + " is now CLOSED for inspection by "
                + inspector.getName());
    }

    @Override
    public void completeInspection(String outcome) {
        if (outcome == null || outcome.isBlank()) {
            throw new IllegalArgumentException("outcome must not be blank");
        }
        underInspection = false;
        inspectionCount++;
        lastInspectionOutcome = outcome;
        System.out.println("[INSPECTION] " + name + " passed inspection: " + outcome + " - reopened");
    }

    @Override
    public String describeState() {
        return "Toilet " + name + " is " + (underInspection ? "CLOSED for inspection" : "OPEN")
                + " (inspections: " + inspectionCount
                + ", last outcome: " + lastInspectionOutcome + ")";
    }

    @Override
    public String toString() {
        return "Toilet[id=" + id + ", name=" + name + ", open=" + !underInspection + "]";
    }
}
