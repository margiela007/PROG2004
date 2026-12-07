import java.util.Objects;

/**
 * A ride: an attraction that only runs when somebody is waiting.
 *
 * <p>A ride implements {@link Inspectable} because it must be closed and
 * inspected by staff from time to time. While an inspection is underway the
 * ride is closed, which the inherited {@link #blockingReason()} already treats
 * as a reason not to run.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private final String rideType;

    private boolean underInspection;
    private int inspectionCount;
    private String lastInspectionOutcome = "never inspected";

    /**
     * @param id               unique identifier of the ride
     * @param name             display name of the ride
     * @param visitorsPerCycle how many visitors one dispatch serves
     * @param rideType         kind of ride, for example "Roller Coaster"
     */
    public Ride(String id, String name, int visitorsPerCycle, String rideType) {
        super(id, name, visitorsPerCycle);
        this.rideType = Objects.requireNonNull(rideType, "rideType must not be null");
        if (rideType.isBlank()) {
            throw new IllegalArgumentException("rideType must not be blank");
        }
    }

    /** @return the kind of ride, for example "Roller Coaster". */
    public String getRideType() {
        return rideType;
    }

    /** @return how many inspections this ride has had today. */
    public int getInspectionCount() {
        return inspectionCount;
    }

    /** @return the outcome of the most recent inspection. */
    public String getLastInspectionOutcome() {
        return lastInspectionOutcome;
    }

    /**
     * A ride only runs with an operator, at least one visitor waiting, and
     * while it is not closed for inspection. The operator and closed checks
     * come from the base class; the empty queue check is specific to a ride.
     */
    @Override
    protected String blockingReason() {
        String base = super.blockingReason();
        if (base != null) {
            return base;
        }
        if (waitingCount() == 0) {
            return "nobody is waiting, so there is no one to ride";
        }
        return null;
    }

    // ------------------------------------------------------------- inspectable

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    @Override
    public void beginInspection(Staff inspector) {
        if (underInspection) {
            System.out.println("[INSPECTION] " + getName() + " is already being inspected");
            return;
        }
        underInspection = true;
        setOpen(false);
        System.out.println("[INSPECTION] " + getName() + " is now CLOSED for inspection by "
                + inspector.getName());
    }

    @Override
    public void completeInspection(String outcome) {
        if (outcome == null || outcome.isBlank()) {
            throw new IllegalArgumentException("outcome must not be blank");
        }
        underInspection = false;
        setOpen(true);
        inspectionCount++;
        lastInspectionOutcome = outcome;
        System.out.println("[INSPECTION] " + getName() + " passed inspection: " + outcome
                + " - reopened");
    }

    @Override
    public String describeState() {
        return "Ride " + getName() + " is " + (underInspection ? "CLOSED for inspection" : "OPEN")
                + " (inspections: " + inspectionCount
                + ", last outcome: " + lastInspectionOutcome + ")";
    }

    /**
     * Reuses the shared attraction details through {@code super.toString()}
     * and appends only what a ride adds.
     */
    @Override
    public String toString() {
        return "Ride[" + super.toString() + ", type=" + rideType + "]";
    }
}
