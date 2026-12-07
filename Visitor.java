import java.util.Objects;

/**
 * A park visitor.
 *
 * <p>A visitor is a {@link Person} with park specific details (ticket type and
 * height). Two visitor objects are considered the same person when they share
 * the same identifier, which is expressed through {@link #equals(Object)} and
 * {@link #hashCode()}. Visitors are naturally ordered by age through
 * {@link Comparable}; the identifier is used as a tie breaker so the order is
 * always stable.</p>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET = "General Admission";

    /** Tallest visitor the park accepts; 0 means "height not recorded". */
    private static final int MAX_HEIGHT_CM = 250;

    private final String ticketType;
    private final int heightCm;

    /**
     * Convenience constructor: supplies a sensible default ticket type.
     *
     * @param id   numeric identifier, digits only
     * @param name the visitor's full name
     * @param age  the visitor's age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET, 0);
    }

    /**
     * Full constructor.
     *
     * @param id         numeric identifier, digits only
     * @param name       the visitor's full name
     * @param age        the visitor's age in years
     * @param ticketType kind of ticket the visitor holds
     * @param heightCm   height in centimetres, or 0 when not recorded
     * @throws IllegalArgumentException if the ticket type or height is invalid
     */
    public Visitor(String id, String name, int age, String ticketType, int heightCm) {
        super(id, name, age);
        this.ticketType = Objects.requireNonNull(ticketType, "ticketType must not be null");
        if (ticketType.isBlank()) {
            throw new IllegalArgumentException("ticketType must not be blank");
        }
        if (heightCm < 0 || heightCm > MAX_HEIGHT_CM) {
            throw new IllegalArgumentException(
                    "heightCm must be between 0 and " + MAX_HEIGHT_CM + ", but was: " + heightCm);
        }
        this.heightCm = heightCm;
    }

    /** @return the kind of ticket this visitor holds. */
    public String getTicketType() {
        return ticketType;
    }

    /** @return the visitor's height in centimetres, or 0 when not recorded. */
    public int getHeightCm() {
        return heightCm;
    }

    /**
     * Natural ordering: youngest first, with the identifier as a tie breaker.
     *
     * @param other the visitor to compare against
     * @return a negative number, zero, or a positive number as this visitor is
     *         younger than, the same age as, or older than {@code other}
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Two visitors refer to the same person when their identifiers match.
     * This is what lets collections such as {@code HashSet} avoid counting
     * the same visitor twice.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        return getId().equals(((Visitor) other).getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /** A visitor's role is simply to enjoy the park with the ticket they hold. */
    @Override
    public String describeRole() {
        return "visitor enjoying the park with a " + ticketType + " ticket";
    }

    /**
     * Reuses the shared details from {@code Person.toString()} through
     * {@code super.toString()} and appends only the visitor specific fields.
     */
    @Override
    public String toString() {
        return "Visitor[" + super.toString()
                + ", ticket=" + ticketType
                + ", height=" + (heightCm > 0 ? heightCm + "cm" : "not recorded")
                + "]";
    }
}
