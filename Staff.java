import java.util.Objects;

/**
 * A member of park staff.
 *
 * <p>Besides the identity data inherited from {@link Person}, a staff member
 * has a role (for example "Ride Operator") and a shift. Staff can inspect
 * anything that honours the {@link Inspectable} contract, which is why the
 * park can reuse the same method for rides, toilets, and future facilities
 * such as car parks without sharing a common ancestor.</p>
 */
public class Staff extends Person {

    /** Shift used when the caller does not supply one. */
    public static final String DEFAULT_SHIFT = "Day";

    private final String role;
    private final String shift;

    /**
     * Convenience constructor: supplies the default day shift.
     *
     * @param id   numeric identifier, digits only
     * @param name the staff member's full name
     * @param age  the staff member's age in years
     * @param role the job this staff member performs
     */
    public Staff(String id, String name, int age, String role) {
        this(id, name, age, role, DEFAULT_SHIFT);
    }

    /**
     * Full constructor.
     *
     * @param id    numeric identifier, digits only
     * @param name  the staff member's full name
     * @param age   the staff member's age in years
     * @param role  the job this staff member performs
     * @param shift the shift this staff member works
     * @throws IllegalArgumentException if the role or shift is blank
     */
    public Staff(String id, String name, int age, String role, String shift) {
        super(id, name, age);
        this.role = Objects.requireNonNull(role, "role must not be null");
        if (role.isBlank()) {
            throw new IllegalArgumentException("role must not be blank");
        }
        this.shift = Objects.requireNonNull(shift, "shift must not be null");
        if (shift.isBlank()) {
            throw new IllegalArgumentException("shift must not be blank");
        }
    }

    /** @return the job this staff member performs. */
    public String getRole() {
        return role;
    }

    /** @return the shift this staff member works. */
    public String getShift() {
        return shift;
    }

    /**
     * Performs a safety inspection on any inspectable thing.
     *
     * <p>The staff member does not need to know whether the target is a ride,
     * a toilet, or a future facility: the {@link Inspectable} interface is the
     * only contract that matters. The object is closed while the inspection is
     * underway and reopened when the outcome has been recorded.</p>
     *
     * @param target the thing to inspect
     * @throws IllegalArgumentException if the target is null
     */
    public void performInspection(Inspectable target) {
        Objects.requireNonNull(target, "target must not be null");
        System.out.println("[INSPECTION] " + getName() + " (" + role + ") starts inspecting "
                + target.getName() + " [" + target.getId() + "]");
        target.beginInspection(this);
        System.out.println("             state while inspecting: " + target.describeState());
        target.completeInspection("Passed by " + getName());
        System.out.println("             state after inspection: " + target.describeState());
    }

    /** Staff members are the same person when their identifiers match. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Staff)) {
            return false;
        }
        return getId().equals(((Staff) other).getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /** A staff member's role is the job they do on their shift. */
    @Override
    public String describeRole() {
        return role + " working the " + shift + " shift";
    }

    /**
     * Reuses the shared details from {@code Person.toString()} through
     * {@code super.toString()} and appends only the staff specific fields.
     */
    @Override
    public String toString() {
        return "Staff[" + super.toString()
                + ", role=" + role
                + ", shift=" + shift
                + "]";
    }
}
