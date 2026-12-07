import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reports that a saved park could not be read back.
 *
 * <p>This is a checked exception on purpose: the caller cannot prevent a file
 * from being missing, unreadable, or corrupted, so the compiler forces every
 * caller to decide what to do about it. The exception also carries the list of
 * problems found, so the caller can report all of them at once instead of one
 * per attempt.</p>
 */
public class ParkLoadException extends Exception {

    /** Keeps the compiler happy about serialising an exception class. */
    private static final long serialVersionUID = 1L;

    private final ArrayList<String> problems;

    /**
     * Creates an exception for a failure that has no per-line problems, such
     * as a missing file.
     *
     * @param message a description of what went wrong
     */
    public ParkLoadException(String message) {
        this(message, new ArrayList<String>());
    }

    /**
     * Creates an exception carrying every problem found while reading.
     *
     * @param message  a summary of what went wrong
     * @param problems the individual problems, one per line of the file
     */
    public ParkLoadException(String message, List<String> problems) {
        super(message);
        this.problems = new ArrayList<>(problems);
    }

    /**
     * @return every individual problem found while reading; empty when the
     *         failure happened before any line could be parsed
     */
    public List<String> getProblems() {
        return Collections.unmodifiableList(problems);
    }

    /** @return how many individual problems were found. */
    public int getProblemCount() {
        return problems.size();
    }
}
