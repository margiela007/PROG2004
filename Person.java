import java.util.Objects;

/**
 * Common identity data shared by everyone the park keeps track of.
 *
 * <p>The class is abstract because the park only ever creates the specific
 * kinds of person it deals with: {@link Staff} and {@link Visitor}. Every
 * field is private and every value is validated in the constructor, so an
 * object can never be created in an invalid state. There are no setters, so
 * external code can read a person's details but cannot corrupt them
 * (encapsulation).</p>
 */
public abstract class Person {

    /** Oldest age the park accepts. Keeps the data realistic. */
    private static final int MAX_AGE = 120;

    private final String id;
    private final String name;
    private final int age;

    /**
     * Creates a person and validates the identity data.
     *
     * @param id   numeric identifier, digits only
     * @param name the person's full name
     * @param age  the person's age in years
     * @throws IllegalArgumentException if any argument is not valid
     */
    protected Person(String id, String name, int age) {
        String checkedId = Objects.requireNonNull(id, "id must not be null");
        if (!checkedId.matches("\\d+")) {
            throw new IllegalArgumentException(
                    "id must contain digits only, but was: " + checkedId);
        }
        String checkedName = Objects.requireNonNull(name, "name must not be null");
        if (checkedName.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (age < 0 || age > MAX_AGE) {
            throw new IllegalArgumentException("age must be between 0 and " + MAX_AGE
                    + ", but was: " + age);
        }
        this.id = checkedId;
        this.name = checkedName;
        this.age = age;
    }

    /** @return the numeric identifier of this person. */
    public String getId() {
        return id;
    }

    /** @return the full name of this person. */
    public String getName() {
        return name;
    }

    /** @return the age of this person in years. */
    public int getAge() {
        return age;
    }

    /** @return a one-line description of the shared identity data. */
    public String getBasicDetails() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }

    /**
     * Answers the same question for every kind of person: what is your role in
     * the park? The parent declares the method as abstract, so each subclass is
     * forced to supply its own answer.
     *
     * @return a short description of this person's role in the park
     */
    public abstract String describeRole();

    /**
     * Returns the shared details only. Subclasses reuse this through
     * {@code super.toString()} and append their own fields, so the common part
     * is formatted in exactly one place.
     */
    @Override
    public String toString() {
        return getBasicDetails();
    }
}
