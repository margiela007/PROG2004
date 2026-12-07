import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The whole park: the collection of all its attractions and the park-wide
 * visitor statistics.
 *
 * <p>Attractions are held in a {@link HashMap} keyed by their identifier, so
 * the park can retrieve any one of them directly in a single step instead of
 * searching through a list. A map does not preserve insertion order, which is
 * fine here: the park looks attractions up by key and the report does not rely
 * on the order it walks them in.</p>
 */
public class Park {

    private final String name;

    /** Identifier to attraction. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /**
     * @param name the name of the park, used in messages and reports
     */
    public Park(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        if (this.name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
    }

    /** @return the name of the park. */
    public String getName() {
        return name;
    }

    /**
     * Registers an attraction so it can be looked up by identifier later.
     *
     * @param attraction the attraction to register
     * @return {@code true} when the attraction was registered, {@code false}
     *         when another attraction already uses that identifier
     * @throws IllegalArgumentException if the attraction is null
     */
    public boolean register(Attraction attraction) {
        Objects.requireNonNull(attraction, "attraction must not be null");
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[PARK] cannot register " + attraction.getId()
                    + ": that identifier is already in use");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[PARK] registered " + attraction.getId() + " - " + attraction.getName());
        return true;
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * @param id the identifier to search for
     * @return the matching attraction, or null when there is none
     */
    public Attraction findById(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("[PARK] no attraction with id " + id);
        } else {
            System.out.println("[PARK] found " + id + " - " + found.getName()
                    + " (served " + found.getSeatsServed() + " seat(s))");
        }
        return found;
    }

    /** @return an unmodifiable view of the registered attractions. */
    public Collection<Attraction> getAttractions() {
        return Collections.unmodifiableCollection(attractions.values());
    }

    /** @return how many attractions are registered. */
    public int size() {
        return attractions.size();
    }

    /** @return the total number of seats served by every attraction. */
    public int totalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getSeatsServed();
        }
        return total;
    }

    /**
     * Collects every distinct visitor the park has served across all
     * attractions. The same visitor attending several attractions is stored
     * once, because {@link Visitor#equals(Object)} compares identifiers.
     *
     * @return the distinct visitors served across the park
     */
    public Set<Visitor> distinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getVisitHistory());
        }
        return distinct;
    }

    /** @return how many different visitors the park has served today. */
    public int countDistinctVisitors() {
        return distinctVisitors().size();
    }

    /** Prints one line per attraction plus the park-wide distinct visitor count. */
    public void printAttractionReport() {
        System.out.println("[PARK] report for " + name + " (" + attractions.size() + " attractions)");
        for (Attraction attraction : attractions.values()) {
            System.out.println("        " + attraction.getId() + " " + attraction.getName()
                    + ": seats served = " + attraction.getSeatsServed()
                    + ", waiting = " + attraction.waitingCount()
                    + ", cycles = " + attraction.getCyclesRun());
        }
        System.out.println("        distinct visitors served across the park: " + countDistinctVisitors());
    }

    @Override
    public String toString() {
        return "Park[name=" + name + ", attractions=" + attractions.size() + "]";
    }
}
