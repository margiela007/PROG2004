import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Reads and writes a whole {@link Park} as a delimited text file.
 *
 * <p>The format is one record per line, with a record type as the first value.
 * A record looks like this:</p>
 *
 * <pre>
 * PARK,Sunny Park
 * ATTRACTION,RIDE,R-01,Thunder Coaster,Roller Coaster,2
 * OPERATOR,3001,Sam Lee,34,Ride Operator
 * QUEUE,1001,Alice Chen,22,General Admission,165
 * HISTORY,1002,Ben Okafor,19,Student,178
 * </pre>
 *
 * <p>{@link File} is only a path: it can say whether the file exists and how
 * big it is, but it cannot read a single character. The data is moved by the
 * stream classes: a low-level {@link FileReader}/{@link FileWriter} wrapped in
 * a high-level {@link BufferedReader}/{@link BufferedWriter}, so lines can be
 * read and written one at a time. Both are opened with try-with-resources, so
 * they are closed on every path, including when an exception is thrown.</p>
 *
 * <p>Saving and loading report failure differently. {@link #save(Park)} lets
 * the checked {@link IOException} escape, and {@link #load()} throws a checked
 * {@link ParkLoadException}. Neither method prints or decides: what a failed
 * save or load means is the caller's decision.</p>
 *
 * <p>Loading is all-or-nothing. Records are collected into local collections
 * while the file is read, and the park is only rebuilt once the whole file has
 * been understood. A single bad line can invalidate records that follow it, so
 * handing back a partial park would silently hand back a different park.</p>
 */
public class ParkStorage {

    private final File file;

    /**
     * @param fileName the path of the file used to store the park
     * @throws NullPointerException     if {@code fileName} is null
     * @throws IllegalArgumentException if {@code fileName} is blank
     */
    public ParkStorage(String fileName) {
        Objects.requireNonNull(fileName, "fileName must not be null");
        if (fileName.isBlank()) {
            throw new IllegalArgumentException("fileName must not be blank");
        }
        this.file = new File(fileName);
    }

    /** @return the path object this storage reads and writes. */
    public File getFile() {
        return file;
    }

    /** Prints what a {@link File} can tell us about this path. */
    public void describeFile() {
        System.out.println("[FILE] name=" + file.getName()
                + ", absolutePath=" + file.getAbsolutePath()
                + ", exists=" + file.exists()
                + ", directory=" + file.isDirectory()
                + ", readable=" + file.canRead()
                + ", length=" + file.length() + " bytes");
    }

    /**
     * Reports whether the file exists and can be read, printing a different
     * message for each failing case.
     *
     * @return {@code true} only when the path is a readable file
     */
    public boolean isFileReadable() {
        if (!file.exists()) {
            System.out.println("[FILE] " + file.getName() + " does not exist at "
                    + file.getAbsolutePath());
            return false;
        }
        if (file.isDirectory()) {
            System.out.println("[FILE] " + file.getName() + " is a directory, not a file");
            return false;
        }
        if (!file.canRead()) {
            System.out.println("[FILE] " + file.getName()
                    + " exists but cannot be read (permissions, or another program may hold it)");
            return false;
        }
        return true;
    }

    /**
     * Writes the park, its attractions, operators, waiting lines and histories
     * to the file.
     *
     * <p>The checked {@link IOException} is left to the caller: only the caller
     * knows whether a failed save should stop the program, be retried, or be
     * shown to a person.</p>
     *
     * @param park the park to save
     * @throws IOException if the file cannot be written
     */
    public void save(Park park) throws IOException {
        Objects.requireNonNull(park, "park must not be null");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("# PROG2004 A2 park backup");
            writer.newLine();
            writer.write("PARK," + park.getName());
            writer.newLine();
            for (Attraction attraction : park.getAttractions()) {
                writeAttraction(writer, attraction);
            }
        }
    }

    /**
     * Reads a park back from the file.
     *
     * <p>The whole file is read and validated before the park is rebuilt. A
     * missing or unreadable file, an I/O failure, and every malformed line are
     * all reported through {@link ParkLoadException}; when several lines are
     * bad they are reported together.</p>
     *
     * @return a complete park
     * @throws ParkLoadException if the file cannot be read or contains a bad line
     */
    public Park load() throws ParkLoadException {
        if (!isFileReadable()) {
            throw new ParkLoadException("cannot load the park from " + file.getName()
                    + ": the file is missing, not a file, or unreadable");
        }

        String parkName = "Restored Park";
        List<Attraction> parsedAttractions = new ArrayList<>();
        Map<Attraction, Staff> operators = new HashMap<>();
        Map<Attraction, List<Visitor>> queues = new HashMap<>();
        Map<Attraction, List<Visitor>> histories = new HashMap<>();
        Set<String> ids = new HashSet<>();
        List<String> problems = new ArrayList<>();
        Attraction current = null;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    // split with -1 keeps empty trailing fields.
                    String[] parts = trimmed.split(",", -1);
                    switch (parts[0]) {
                        case "PARK":
                            if (parts.length < 2 || parts[1].isBlank()) {
                                throw new IllegalArgumentException("PARK record needs a name");
                            }
                            parkName = parts[1];
                            break;
                        case "ATTRACTION":
                            Attraction parsed = createAttraction(parts);
                            if (!ids.add(parsed.getId())) {
                                throw new IllegalArgumentException(
                                        "duplicate attraction id: " + parsed.getId());
                            }
                            current = parsed;
                            parsedAttractions.add(current);
                            queues.put(current, new ArrayList<Visitor>());
                            histories.put(current, new ArrayList<Visitor>());
                            break;
                        case "OPERATOR":
                            if (current == null) {
                                throw new IllegalArgumentException(
                                        "record appears before any ATTRACTION record");
                            }
                            operators.put(current, createStaff(parts));
                            break;
                        case "QUEUE":
                            if (current == null) {
                                throw new IllegalArgumentException(
                                        "record appears before any ATTRACTION record");
                            }
                            queues.get(current).add(createVisitor(parts));
                            break;
                        case "HISTORY":
                            if (current == null) {
                                throw new IllegalArgumentException(
                                        "record appears before any ATTRACTION record");
                            }
                            histories.get(current).add(createVisitor(parts));
                            break;
                        default:
                            throw new IllegalArgumentException(
                                    "unknown record type: " + parts[0]);
                    }
                } catch (RuntimeException exception) {
                    // A short line, an unknown tag and a non-numeric value are
                    // all detected here; record the problem and keep reading so
                    // every problem is reported in one pass.
                    problems.add("line " + lineNumber + ": " + exception.getMessage());
                }
            }
        } catch (IOException exception) {
            throw new ParkLoadException("failed while reading " + file.getName(), problems);
        }

        if (!problems.isEmpty()) {
            throw new ParkLoadException(problems.size() + " problem(s) found in "
                    + file.getName(), problems);
        }

        // The file was understood in full, so the park is rebuilt in one go.
        Park park = new Park(parkName);
        for (Attraction attraction : parsedAttractions) {
            park.register(attraction);
            Staff operator = operators.get(attraction);
            if (operator != null) {
                attraction.assignOperator(operator);
            }
            for (Visitor visitor : queues.get(attraction)) {
                attraction.addVisitorToLine(visitor);
            }
            for (Visitor visitor : histories.get(attraction)) {
                attraction.recordVisit(visitor);
            }
        }
        return park;
    }

    // ------------------------------------------------------------- save helpers

    private void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            writeLine(writer, "ATTRACTION,RIDE," + ride.getId() + "," + ride.getName() + ","
                    + ride.getRideType() + "," + ride.getVisitorsPerCycle());
        } else if (attraction instanceof Show) {
            Show show = (Show) attraction;
            writeLine(writer, "ATTRACTION,SHOW," + show.getId() + "," + show.getName() + ","
                    + show.getPerformer() + "," + show.getDurationMinutes() + ","
                    + show.getVisitorsPerCycle());
        } else {
            throw new IllegalStateException("unsupported attraction type: " + attraction.getId());
        }

        Staff operator = attraction.getOperator();
        if (operator != null) {
            writeLine(writer, "OPERATOR," + operator.getId() + "," + operator.getName() + ","
                    + operator.getAge() + "," + operator.getRole());
        }
        for (Visitor visitor : attraction.getWaitingLine()) {
            writeVisitor(writer, "QUEUE", visitor);
        }
        for (Visitor visitor : attraction.getVisitHistory()) {
            writeVisitor(writer, "HISTORY", visitor);
        }
    }

    private void writeVisitor(BufferedWriter writer, String recordType, Visitor visitor)
            throws IOException {
        writeLine(writer, recordType + "," + visitor.getId() + "," + visitor.getName() + ","
                + visitor.getAge() + "," + visitor.getTicketType() + "," + visitor.getHeightCm());
    }

    private void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    // ------------------------------------------------------------- load helpers

    private Attraction createAttraction(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("ATTRACTION record is missing its kind");
        }
        String kind = parts[1];
        if ("RIDE".equals(kind)) {
            requireLength(parts, 6, "RIDE");
            return new Ride(parts[2], parts[3], Integer.parseInt(parts[5]), parts[4]);
        }
        if ("SHOW".equals(kind)) {
            requireLength(parts, 7, "SHOW");
            return new Show(parts[2], parts[3], parts[4],
                    Integer.parseInt(parts[5]), Integer.parseInt(parts[6]));
        }
        throw new IllegalArgumentException("unknown attraction kind: " + kind);
    }

    private Staff createStaff(String[] parts) {
        requireLength(parts, 5, "OPERATOR");
        return new Staff(parts[1], parts[2], Integer.parseInt(parts[3]), parts[4]);
    }

    private Visitor createVisitor(String[] parts) {
        requireLength(parts, 6, parts[0]);
        return new Visitor(parts[1], parts[2], Integer.parseInt(parts[3]),
                parts[4], Integer.parseInt(parts[5]));
    }

    private void requireLength(String[] parts, int expected, String recordType) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(recordType + " record needs " + expected
                    + " values but found " + parts.length);
        }
    }
}
