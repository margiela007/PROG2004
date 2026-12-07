import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * The shared core of every attraction.
 *
 * <p>An attraction owns a unique identifier, a name, a waiting line, a history
 * of visitors it has served, an optional operator, the number of visitors it
 * serves per cycle, and a count of how many cycles it has run. The class is
 * abstract so that nobody can create a "generic attraction": only the concrete
 * kinds, {@link Ride} and {@link Show}, exist.</p>
 *
 * <p>Whether a cycle may run differs per kind, so {@link #runCycle()} is a
 * template method: it contains the machinery that is identical for every
 * attraction and delegates the deciding rule to {@link #blockingReason()},
 * which subclasses override.</p>
 */
public abstract class Attraction {

    private final String id;
    private final String name;
    private final int visitorsPerCycle;

    /**
     * FIFO queue: the first visitor to join is the first to be served.
     * {@code ArrayDeque} is the class Java recommends for a queue; it does not
     * accept null elements and is faster than a linked list here.
     */
    private final Queue<Visitor> waitingLine = new ArrayDeque<>();

    /** Served visitors, in the order they were served. Duplicates are allowed. */
    private final List<Visitor> visitHistory = new ArrayList<>();

    private Staff operator;
    private boolean open = true;
    private int cyclesRun;

    /**
     * @param id               unique identifier of the attraction
     * @param name             display name of the attraction
     * @param visitorsPerCycle how many visitors one cycle can serve
     * @throws IllegalArgumentException if an argument is not valid
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        if (this.id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        this.name = Objects.requireNonNull(name, "name must not be null");
        if (this.name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (visitorsPerCycle <= 0) {
            throw new IllegalArgumentException(
                    "visitorsPerCycle must be positive, but was: " + visitorsPerCycle);
        }
        this.visitorsPerCycle = visitorsPerCycle;
    }

    // ---------------------------------------------------------------- identity

    /** @return the unique identifier of this attraction. */
    public String getId() {
        return id;
    }

    /** @return the display name of this attraction. */
    public String getName() {
        return name;
    }

    /** @return how many visitors this attraction serves in one cycle. */
    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /** @return how many cycles this attraction has run today. */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /** @return {@code true} unless the attraction is closed for inspection. */
    public boolean isOpen() {
        return open;
    }

    // ---------------------------------------------------------------- operator

    /** @return the staff member currently operating this attraction, or null. */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Assigns a staff member to operate this attraction.
     *
     * @param staff the staff member taking over the attraction
     * @throws IllegalArgumentException if the staff member is null
     */
    public void assignOperator(Staff staff) {
        Objects.requireNonNull(staff, "staff must not be null");
        this.operator = staff;
        System.out.println("[OPERATOR] " + name + " is now operated by " + staff.getName()
                + " (" + staff.getRole() + ")");
    }

    /** Removes the current operator, if there is one. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[OPERATOR] " + name + " has no operator to remove");
            return;
        }
        String previous = operator.getName();
        this.operator = null;
        System.out.println("[OPERATOR] " + previous + " was removed from " + name);
    }

    // ------------------------------------------------------------ waiting line

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor joining the line
     * @throws IllegalArgumentException if the visitor is null
     */
    public void addVisitorToLine(Visitor visitor) {
        Objects.requireNonNull(visitor, "visitor must not be null");
        waitingLine.offer(visitor);
        System.out.println("[LINE] " + visitor.getName() + " joined the line for " + name
                + " (position " + waitingLine.size() + ")");
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor to be served, or null when the line is empty
     */
    public Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[LINE] " + name + " has no visitors waiting");
            return null;
        }
        System.out.println("[LINE] " + next.getName() + " was taken from the front of the line for " + name);
        return next;
    }

    /** @return how many visitors are currently waiting. */
    public int waitingCount() {
        return waitingLine.size();
    }

    /** @return an unmodifiable copy of the waiting line, front first. */
    public List<Visitor> getWaitingLine() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /** Prints every waiting visitor in the order they joined. */
    public void displayWaitingLine() {
        printThroughIterator(waitingLine.iterator(),
                "[LINE] " + name + " waiting (" + waitingLine.size() + "):");
    }

    // ------------------------------------------------------------ visit history

    /**
     * Records that this attraction has served a visitor.
     *
     * @param visitor the visitor who was served
     */
    public void recordVisit(Visitor visitor) {
        visitHistory.add(visitor);
        System.out.println("[HISTORY] " + name + " recorded " + visitor.getName()
                + " as served (" + visitHistory.size() + " record(s))");
    }

    /**
     * Reports whether this visitor already appears in the history.
     *
     * @param visitor the visitor to look for
     * @return {@code true} if this visitor already appears in the history
     */
    public boolean hasServed(Visitor visitor) {
        return visitHistory.contains(visitor);
    }

    /** @return how many visits are recorded in the history. */
    public int historyCount() {
        return visitHistory.size();
    }

    /** @return how many "seats" this attraction has served (history size). */
    public int getSeatsServed() {
        return visitHistory.size();
    }

    /** @return an unmodifiable view of the visit history. */
    public List<Visitor> getVisitHistory() {
        return Collections.unmodifiableList(visitHistory);
    }

    /** Prints the history in the order visitors were served. */
    public void displayHistory() {
        printThroughIterator(visitHistory.iterator(), "[HISTORY] " + name + " served ("
                + visitHistory.size() + "), in service order:");
    }

    /** Prints the history ordered by visitor age, using {@link Visitor#compareTo}. */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted);
        printThroughIterator(sorted.iterator(), "[HISTORY] " + name + " served, ordered by age:");
    }

    /** Prints the history ordered by name and then age, using a {@code Comparator}. */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        sorted.sort(new NameThenAgeComparator());
        printThroughIterator(sorted.iterator(),
                "[HISTORY] " + name + " served, ordered by name then age:");
    }

    // ------------------------------------------------------------------ cycles

    /**
     * Opens or closes the attraction. Package use is meant for inspection
     * handling inside the concrete kinds.
     *
     * @param open the new open state
     */
    protected void setOpen(boolean open) {
        this.open = open;
    }

    /**
     * Decides whether a cycle can run.
     *
     * <p>The base rule covers everything every attraction has in common: an
     * operator must be assigned and the attraction must not be closed for
     * inspection. Subclasses add their own rule.</p>
     *
     * @return null when a cycle may run, otherwise a message explaining why not
     */
    protected String blockingReason() {
        if (operator == null) {
            return "no operator is assigned";
        }
        if (!open) {
            return "it is currently closed for inspection";
        }
        return null;
    }

    /**
     * Runs one cycle of this attraction.
     *
     * <p>This is the template method: the shared machinery (check the rule,
     * take visitors from the front of the line, move them into the history,
     * count the cycle, log the result) lives here once, while the deciding
     * rule is supplied by each kind through {@link #blockingReason()}.</p>
     *
     * @return how many visitors were served in this cycle (0 when it refused)
     */
    public final int runCycle() {
        String reason = blockingReason();
        if (reason != null) {
            System.out.println("[CYCLE REFUSED] " + name + " (" + id + "): " + reason);
            return 0;
        }

        List<Visitor> served = new ArrayList<>();
        while (served.size() < visitorsPerCycle && !waitingLine.isEmpty()) {
            served.add(waitingLine.poll());
        }
        for (Visitor visitor : served) {
            visitHistory.add(visitor);
        }
        cyclesRun++;

        if (served.isEmpty()) {
            System.out.println("[CYCLE] " + name + " ran cycle #" + cyclesRun
                    + " to an empty house (0 visitors served)");
        } else {
            System.out.println("[CYCLE] " + name + " ran cycle #" + cyclesRun + " and served "
                    + served.size() + " visitor(s): " + namesOf(served));
        }
        return served.size();
    }

    // ----------------------------------------------------------------- helpers

    /** Prints a short status line; used by the demonstration and the report. */
    public void printStatus() {
        System.out.println("[STATUS] " + id + " " + name
                + " | open=" + open
                + " | operator=" + (operator == null ? "none" : operator.getName())
                + " | waiting=" + waitingLine.size()
                + " | served=" + visitHistory.size()
                + " | cycles=" + cyclesRun);
    }

    /**
     * @param visitor the visitor to describe
     * @return the visitor's name with id and age, for readable console output
     */
    protected static String describe(Visitor visitor) {
        return visitor.getName() + " (id " + visitor.getId() + ", age " + visitor.getAge() + ")";
    }

    /**
     * Universal traversal: takes an {@link Iterator} rather than a specific
     * collection, so the same method can walk a queue, a list, a sorted copy,
     * or a set. The caller decides where the iterator comes from.
     *
     * @param iterator the iterator to walk
     * @param heading  the line printed before the elements
     */
    private void printThroughIterator(Iterator<Visitor> iterator, String heading) {
        System.out.println(heading);
        if (!iterator.hasNext()) {
            System.out.println("        (nothing recorded)");
            return;
        }
        int position = 1;
        while (iterator.hasNext()) {
            System.out.println("        " + position + ". " + describe(iterator.next()));
            position++;
        }
    }

    private static String namesOf(List<Visitor> visitors) {
        List<String> names = new ArrayList<>();
        for (Visitor visitor : visitors) {
            names.add(visitor.getName());
        }
        return String.join(", ", names);
    }

    /**
     * Returns the details every attraction shares. Subclasses reuse this
     * through {@code super.toString()} and append their own fields.
     */
    @Override
    public String toString() {
        return "id=" + id + ", name=" + name + ", visitorsPerCycle=" + visitorsPerCycle;
    }
}
