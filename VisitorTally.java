/**
 * A single park-wide tally of visitors served, shared by every attraction that
 * runs concurrently in Part 8.
 *
 * <p>Several threads may call {@link #addServed(int)} at the same time. Both
 * methods are {@code synchronized}, so only one thread at a time can read or
 * change the total. Without that protection, two threads could read the same
 * value, both add their own, and one update would be lost.</p>
 */
public class VisitorTally {

    private int totalServed;

    /** Creates an empty tally whose total starts at zero. */
    public VisitorTally() {
        // Nothing to initialise: the field already defaults to zero.
    }

    /**
     * Adds the number of seats served by one cycle to the park-wide total.
     *
     * @param seats how many visitors were served; must not be negative
     */
    public synchronized void addServed(int seats) {
        if (seats < 0) {
            throw new IllegalArgumentException("seats must not be negative, but was: " + seats);
        }
        totalServed += seats;
    }

    /** @return the park-wide total of visitors served so far. */
    public synchronized int getTotalServed() {
        return totalServed;
    }

    /** @return a readable summary of the tally. */
    @Override
    public synchronized String toString() {
        return "VisitorTally[totalServed=" + totalServed + "]";
    }
}
