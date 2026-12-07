import java.util.Comparator;

/**
 * Orders visitors by name and then by age.
 *
 * <p>Age ordering is already the natural ordering of {@link Visitor}, but the
 * park also wants a second, independent order based on two different pieces of
 * a visitor's information. A named {@code Comparator} class expresses that
 * without changing the visitor class, and without relying on lambdas.</p>
 */
public class NameThenAgeComparator implements Comparator<Visitor> {

    /** Creates the comparator; it holds no state of its own. */
    public NameThenAgeComparator() {
        // No state to initialise.
    }

    /**
     * Compares two visitors by name, then by age, then by identifier so that
     * the ordering is total and stable.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number, zero, or a positive number as {@code first}
     *         comes before, is equal to, or comes after {@code second}
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareTo(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byAge = Integer.compare(first.getAge(), second.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return first.getId().compareTo(second.getId());
    }
}
