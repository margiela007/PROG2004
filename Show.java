import java.util.Objects;

/**
 * A show: an attraction that runs whether or not anyone is waiting.
 *
 * <p>A performance goes ahead even to an empty house, and an empty performance
 * still counts as a cycle. A show is not {@link Inspectable} because it is
 * only performers on a stage, so it never has to close for an inspection.</p>
 */
public class Show extends Attraction {

    private final String performer;
    private final int durationMinutes;

    /**
     * @param id               unique identifier of the show
     * @param name             display name of the show
     * @param performer        the troupe or performer putting the show on
     * @param durationMinutes  how long one performance lasts
     * @param visitorsPerCycle how many visitors are admitted per performance
     */
    public Show(String id, String name, String performer, int durationMinutes, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
        this.performer = Objects.requireNonNull(performer, "performer must not be null");
        if (performer.isBlank()) {
            throw new IllegalArgumentException("performer must not be blank");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException(
                    "durationMinutes must be positive, but was: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /** @return the troupe or performer putting the show on. */
    public String getPerformer() {
        return performer;
    }

    /** @return how long one performance lasts, in minutes. */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * A show runs with an operator whether or not anyone is waiting, so the
     * only applicable rule is the shared base one (an operator must exist).
     * The queue is deliberately not inspected here.
     */
    @Override
    protected String blockingReason() {
        return super.blockingReason();
    }

    /**
     * Reuses the shared attraction details through {@code super.toString()}
     * and appends only what a show adds.
     */
    @Override
    public String toString() {
        return "Show[" + super.toString()
                + ", performer=" + performer
                + ", duration=" + durationMinutes + "min]";
    }
}
