/**
 * The reusable contract for anything in the park that staff can inspect.
 *
 * <p>The interface deliberately contains nothing about attractions: a toilet
 * can be inspected but is not an attraction and shares no ancestor with a
 * ride. Anything specific to running an attraction (waiting lines, cycles,
 * histories) therefore has no place in this contract.</p>
 *
 * <p>Implementing classes are responsible for being closed (unusable) while an
 * inspection is underway and reopened once the outcome has been recorded.</p>
 */
public interface Inspectable {

    /** @return the unique identifier of the inspectable thing. */
    String getId();

    /** @return the display name of the inspectable thing. */
    String getName();

    /** @return {@code true} while an inspection is in progress. */
    boolean isUnderInspection();

    /**
     * @return a short, human readable description of the current state,
     *         including whether the object is open or closed for inspection
     */
    String describeState();

    /**
     * Starts an inspection and closes the object so that it cannot be used.
     *
     * @param inspector the staff member carrying out the inspection
     */
    void beginInspection(Staff inspector);

    /**
     * Records the outcome of the inspection and reopens the object.
     *
     * @param outcome a description of the inspection result
     */
    void completeInspection(String outcome);
}
