import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PROG2004 Assessment 2 - Theme park attraction and visitor management system.
 *
 * <p>This class contains the {@code main} method that demonstrates the eight
 * parts of the assessment independently. There is no user interface: the
 * console output is the only window into the running system, so every method
 * that changes something prints a clear message saying what happened.</p>
 */
public class AssignmentTwo {

    /** Utility class: the program is started through {@link #main(String[])}. */
    private AssignmentTwo() {
        // No instances are needed.
    }

    /**
     * Runs the scripted simulation for all eight parts.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        // =====================================================================
        // PART 1 - Modelling the park's people
        // =====================================================================
        header("PART 1 - Modelling the park's people");

        // Two staff members and five visitors. Every object is created through
        // a constructor that validates its data, so invalid objects cannot exist.
        Staff operator = new Staff("3001", "Sam Lee", 34, "Ride Operator");
        Staff host = new Staff("3002", "Priya Nair", 29, "Show Host", "Evening");

        Visitor alice = new Visitor("1001", "Alice Chen", 22);
        Visitor ben = new Visitor("1002", "Ben Okafor", 19, "Student", 178);
        Visitor chloe = new Visitor("1003", "Chloe Martin", 27);
        Visitor dev = new Visitor("1004", "Dev Patel", 35);
        Visitor ella = new Visitor("1005", "Ella Wong", 19);

        System.out.println("Staff created:");
        System.out.println("  " + operator);
        System.out.println("  " + host);

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(alice);
        visitors.add(ben);
        visitors.add(chloe);
        visitors.add(dev);
        visitors.add(ella);

        System.out.println("Visitors created (Alice and Chloe used the short constructor,"
                + " which supplies a default ticket type):");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        // Polymorphism: one List<Person> can hold both kinds, and each object
        // answers describeRole() in its own way. The abstract method on Person
        // forces every subclass to provide an answer.
        List<Person> people = new ArrayList<>();
        people.add(operator);
        people.add(host);
        people.addAll(visitors);
        System.out.println("Every person describes their own role (polymorphic call):");
        for (Person person : people) {
            System.out.println("  " + person.getName() + " -> " + person.describeRole());
        }

        // Ordering visitors by age uses the natural ordering implemented by
        // Visitor.compareTo, so Collections.sort needs no extra Comparator.
        Collections.sort(visitors);
        System.out.println("Visitors ordered by age:");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor.getName() + " - age " + visitor.getAge());
        }

        // Two objects with the same identifier represent the same person.
        Visitor aliceAgain = new Visitor("1001", "Alice Chen", 22);
        System.out.println("Same identifier means same person: alice.equals(aliceAgain) = "
                + alice.equals(aliceAgain));

        // Encapsulation proof: the constructor refuses an invalid identifier.
        try {
            Visitor invalid = new Visitor("10A1", "Invalid Visitor", 20);
            System.out.println("ERROR: an invalid visitor was created: " + invalid);
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid visitor rejected: " + exception.getMessage());
        }

        // A missing argument is a different failure from a wrong value:
        // Objects.requireNonNull reports it as a NullPointerException.
        try {
            Visitor nameless = new Visitor(null, "No Id", 20);
            System.out.println("ERROR: a visitor with no id was created: " + nameless);
        } catch (NullPointerException exception) {
            System.out.println("Missing argument rejected: " + exception.getMessage());
        }

        // =====================================================================
        // PART 2 - Modelling the park's attractions and their capabilities
        // =====================================================================
        header("PART 2 - Modelling the park's attractions and their capabilities");

        // Attraction is abstract, so only the concrete kinds can be created.
        Ride coaster = new Ride("R-01", "Thunder Coaster", 2, "Roller Coaster");
        Show parade = new Show("S-01", "Starlight Parade", "The Star Troupe", 25, 3);
        Toilet toilet = new Toilet("T-01", "Main Plaza Toilet");

        System.out.println("Attractions and facilities created:");
        System.out.println("  " + coaster);
        System.out.println("  " + parade);
        System.out.println("  " + toilet);

        // An operator can be assigned, removed, and assigned again.
        coaster.assignOperator(operator);
        System.out.println("Operator of " + coaster.getName() + " is now: "
                + coaster.getOperator().getName());
        coaster.removeOperator();
        System.out.println("Operator after removal: " + coaster.getOperator());
        coaster.assignOperator(operator);

        // A show is not an attraction that must be inspected: a toilet and a
        // ride are, even though they share no common ancestor.
        System.out.println("Show implements Inspectable? " + (parade instanceof Inspectable));
        System.out.println("Toilet implements Inspectable? " + (toilet instanceof Inspectable));

        // Programming to the interface: this array only knows that its
        // elements can be inspected, not which concrete class each one is.
        // One staff method serves both, because both honour the contract.
        Inspectable[] thingsToInspect = {coaster, toilet};
        for (Inspectable thing : thingsToInspect) {
            operator.performInspection(thing);
        }

        // =====================================================================
        // PART 3 - The waiting line
        // =====================================================================
        header("PART 3 - The waiting line");

        Ride carousel = new Ride("R-02", "Merry-Go-Round", 2, "Carousel");
        carousel.addVisitorToLine(alice);
        carousel.addVisitorToLine(ben);
        carousel.addVisitorToLine(chloe);

        carousel.displayWaitingLine();
        Visitor nextToServe = carousel.removeNextVisitor();
        System.out.println("Next visitor to be served was "
                + (nextToServe == null ? "nobody" : nextToServe.getName()));
        carousel.displayWaitingLine();

        // Removing from an empty line must be reported, not crash.
        carousel.removeNextVisitor();
        carousel.removeNextVisitor();
        carousel.removeNextVisitor();

        // =====================================================================
        // PART 4 - The visit history
        // =====================================================================
        header("PART 4 - The visit history");

        Ride darkRide = new Ride("R-03", "Ghost House", 2, "Dark Ride");
        darkRide.recordVisit(chloe);
        darkRide.recordVisit(alice);
        darkRide.recordVisit(ella);
        darkRide.recordVisit(ben);
        // The same visitor may legitimately be served more than once.
        darkRide.recordVisit(alice);

        System.out.println("History size: " + darkRide.historyCount());
        System.out.println("Has Chloe been served? " + darkRide.hasServed(chloe));
        System.out.println("Has Dev been served? " + darkRide.hasServed(dev));

        darkRide.displayHistory();
        darkRide.displayHistoryByAge();
        darkRide.displayHistoryByNameThenAge();

        // =====================================================================
        // PART 5 - Operating an attraction
        // =====================================================================
        header("PART 5 - Operating an attraction");

        Ride dragonFlight = new Ride("R-04", "Dragon Flight", 2, "Suspended Coaster");
        Show magicShow = new Show("S-02", "Magic of Lights", "Illusion Crew", 20, 3);

        dragonFlight.assignOperator(operator);
        magicShow.assignOperator(host);
        dragonFlight.addVisitorToLine(alice);
        dragonFlight.addVisitorToLine(ben);
        dragonFlight.addVisitorToLine(chloe);
        magicShow.addVisitorToLine(dev);

        System.out.println("Before any cycle:");
        dragonFlight.printStatus();
        magicShow.printStatus();

        // The ride serves a batch of two; the show serves its single guest.
        dragonFlight.runCycle();
        magicShow.runCycle();

        System.out.println("After the first cycles:");
        dragonFlight.printStatus();
        magicShow.printStatus();

        // A ride with an empty queue must refuse to run and say why.
        Ride lonelyRide = new Ride("R-05", "Quiet Coaster", 2, "Roller Coaster");
        lonelyRide.assignOperator(operator);
        lonelyRide.runCycle();

        // A ride closed for inspection must refuse to run too.
        dragonFlight.beginInspection(operator);
        dragonFlight.runCycle();
        dragonFlight.completeInspection("Passed by Sam Lee");
        dragonFlight.runCycle();

        // A show goes ahead even to an empty house, and it still counts.
        magicShow.runCycle();
        magicShow.printStatus();

        // =====================================================================
        // PART 6 - Managing the park
        // =====================================================================
        header("PART 6 - Managing the park");

        Park sunnyPark = new Park("Sunny Park");
        Ride thunder = new Ride("R-10", "Thunder Coaster", 2, "Roller Coaster");
        Ride wheel = new Ride("R-11", "Giant Wheel", 4, "Observation Wheel");
        Show starlight = new Show("S-10", "Starlight Parade", "Star Troupe", 25, 3);

        sunnyPark.register(thunder);
        sunnyPark.register(wheel);
        sunnyPark.register(starlight);
        // A duplicate identifier must be rejected.
        sunnyPark.register(new Ride("R-10", "Copy Cat Coaster", 1, "Roller Coaster"));

        thunder.assignOperator(operator);
        thunder.recordVisit(alice);
        thunder.recordVisit(ben);
        wheel.recordVisit(alice);
        wheel.recordVisit(chloe);
        starlight.assignOperator(host);
        starlight.recordVisit(alice);
        starlight.recordVisit(dev);

        // Direct lookup by identifier, without scanning the collection.
        Attraction found = sunnyPark.findById("R-11");
        System.out.println("Looked up: " + found);
        sunnyPark.findById("R-99");

        sunnyPark.printAttractionReport();
        // Alice attended three attractions but is one distinct visitor.
        System.out.println("Distinct visitors: " + sunnyPark.countDistinctVisitors());
        Set<Visitor> distinct = sunnyPark.distinctVisitors();
        for (Visitor visitor : distinct) {
            System.out.println("  distinct: " + visitor.getName() + " (id " + visitor.getId() + ")");
        }

        // =====================================================================
        // PART 7 - Backing up and restoring the park
        // =====================================================================
        header("PART 7 - Backing up and restoring the park");

        Park backupPark = new Park("Backup Park");
        Ride logFlume = new Ride("R-20", "Log Flume", 2, "Water Ride");
        Show circus = new Show("S-20", "Circus Night", "The Flying Fleet", 30, 2);
        backupPark.register(logFlume);
        backupPark.register(circus);

        logFlume.assignOperator(operator);
        logFlume.addVisitorToLine(alice);
        logFlume.addVisitorToLine(ben);
        logFlume.recordVisit(chloe);
        logFlume.recordVisit(dev);
        circus.assignOperator(host);
        circus.addVisitorToLine(ella);
        circus.recordVisit(alice);

        System.out.println("Park before saving:");
        backupPark.printAttractionReport();

        ParkStorage storage = new ParkStorage("A2-park-data.csv");
        // A File is only a path: it can describe the location, but it cannot
        // read or write a single character of the data.
        // Start from a clean slate so the before/after difference is visible.
        File dataFile = storage.getFile();
        if (dataFile.exists()) {
            System.out.println("[FILE] removing the file left by an earlier run");
            dataFile.delete();
        }
        storage.describeFile();
        System.out.println("File readable before saving? " + storage.isFileReadable());

        try {
            storage.save(backupPark);
            System.out.println("[SAVE] wrote " + backupPark.size() + " attraction(s) to "
                    + storage.getFile().getAbsolutePath());
        } catch (IOException exception) {
            System.out.println("[SAVE] failed to write " + storage.getFile().getName()
                    + " - the folder may not exist or the file may be read-only");
        }

        // The same path is readable now that the file exists.
        storage.describeFile();
        System.out.println("File readable after saving? " + storage.isFileReadable());

        System.out.println("Loading the file into a fresh park...");
        Park restored;
        try {
            restored = storage.load();
            System.out.println("[LOAD] restored " + restored.size()
                    + " attraction(s) from " + storage.getFile().getName());
        } catch (ParkLoadException exception) {
            // load() neither prints nor decides: the caller chooses to carry on.
            System.out.println("[LOAD] could not restore the park: " + exception.getMessage());
            for (String problem : exception.getProblems()) {
                System.out.println("        - " + problem);
            }
            System.out.println("[LOAD] carrying on with an empty park");
            restored = new Park("Empty Park");
        }
        System.out.println("Restored park:");
        restored.printAttractionReport();

        System.out.println("Comparing original and restored attractions:");
        for (Attraction original : backupPark.getAttractions()) {
            Attraction copy = restored.findById(original.getId());
            boolean matches = copy != null
                    && copy.getName().equals(original.getName())
                    && sameOperator(copy, original)
                    && sameVisitors(copy.getWaitingLine(), original.getWaitingLine())
                    && sameVisitors(copy.getVisitHistory(), original.getVisitHistory());
            System.out.println("  " + original.getId() + " restored correctly: " + matches);
        }

        // A deliberately corrupted file: every problem is reported together and
        // no partial park is returned. One bad line can invalidate the records
        // that follow it, so a partial park would not be "the same park minus a
        // few lines" - it would be a different park.
        writeCorruptedFile("A2-park-corrupt.csv");
        try {
            Park recovered = new ParkStorage("A2-park-corrupt.csv").load();
            System.out.println("Unexpected: the corrupt file loaded " + recovered.size()
                    + " attractions");
        } catch (ParkLoadException exception) {
            System.out.println("[LOAD] corrupt file rejected: " + exception.getMessage());
            for (String problem : exception.getProblems()) {
                System.out.println("        - " + problem);
            }
            System.out.println("[LOAD] all-or-nothing: nothing was returned, so no partial park escapes");
        }

        // A missing file is reported, and the caller chooses to carry on.
        try {
            new ParkStorage("A2-park-does-not-exist.csv").load();
        } catch (ParkLoadException exception) {
            System.out.println("[LOAD] missing file handled: " + exception.getMessage());
            System.out.println("[LOAD] carrying on with a new empty park");
        }

        // A save into a folder that does not exist reports the checked
        // IOException rather than silently failing.
        try {
            new ParkStorage("A2-missing-folder/park.csv").save(backupPark);
            System.out.println("Unexpected: saving into a missing folder succeeded");
        } catch (IOException exception) {
            System.out.println("[SAVE] saving into a missing folder reported: "
                    + exception.getClass().getSimpleName());
        }

        // =====================================================================
        // PART 8 - Running the park concurrently
        // =====================================================================
        header("PART 8 - Running the park concurrently");

        Park busyPark = new Park("Busy Park");
        Ride comet = new Ride("R-30", "Comet Coaster", 2, "Roller Coaster");
        Ride teaCups = new Ride("R-31", "Tea Cups", 3, "Spinning Ride");
        Show acrobats = new Show("S-30", "Acrobat Show", "Sky Troupe", 20, 2);
        busyPark.register(comet);
        busyPark.register(teaCups);
        busyPark.register(acrobats);

        comet.assignOperator(operator);
        teaCups.assignOperator(operator);
        acrobats.assignOperator(host);
        for (int i = 0; i < 6; i++) {
            comet.addVisitorToLine(new Visitor("200" + i, "Comet Guest " + i, 20 + i));
        }
        for (int i = 0; i < 5; i++) {
            teaCups.addVisitorToLine(new Visitor("210" + i, "Tea Guest " + i, 21 + i));
        }
        for (int i = 0; i < 4; i++) {
            acrobats.addVisitorToLine(new Visitor("220" + i, "Show Guest " + i, 22 + i));
        }

        int seatsBefore = busyPark.totalSeatsServed();
        VisitorTally tally = new VisitorTally();

        // A fixed-size pool bounds the load. Its size is based on what the
        // machine can really run at once: never more workers than there are
        // attractions to run, and never more than the CPU can execute. A
        // cached pool would be wrong here: under load it keeps creating
        // threads with no upper limit.
        int cores = Runtime.getRuntime().availableProcessors();
        int poolSize = Math.min(busyPark.size(), Math.max(1, cores));
        System.out.println("[CONCURRENCY] CPU cores available: " + cores
                + ", worker threads in the pool: " + poolSize);

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        for (Attraction attraction : busyPark.getAttractions()) {
            pool.submit(new AttractionCycleTask(attraction, 4, tally, 40));
        }
        pool.shutdown();
        try {
            boolean finished = pool.awaitTermination(2, TimeUnit.MINUTES);
            System.out.println("[CONCURRENCY] every task finished: " + finished);
            if (!finished) {
                System.out.println("[CONCURRENCY] WARNING: some tasks were still running"
                        + " when the wait timed out");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("[CONCURRENCY] main was interrupted while waiting for the pool");
        }

        int seatsAfter = busyPark.totalSeatsServed();
        int newlyServed = seatsAfter - seatsBefore;
        System.out.println("[CONCURRENCY] shared tally          : " + tally.getTotalServed());
        System.out.println("[CONCURRENCY] seats recorded by park : " + newlyServed);
        System.out.println("[CONCURRENCY] totals agree           : "
                + (tally.getTotalServed() == newlyServed));

        busyPark.printAttractionReport();

        header("END OF DEMONSTRATION");
    }

    /**
     * Prints a banner so the eight parts are easy to find in the console.
     *
     * @param title the title of the section that is starting
     */
    private static void header(String title) {
        System.out.println();
        System.out.println("==================================================================");
        System.out.println(title);
        System.out.println("==================================================================");
    }

    /**
     * Writes a file that mixes valid records with malformed ones, so the load
     * behaviour can be demonstrated.
     *
     * @param fileName the file to create
     */
    private static void writeCorruptedFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("PARK,Corrupted Park");
            writer.newLine();
            // A record that refers to an attraction that has not been read yet.
            writer.write("QUEUE,1099,Orphan Guest,30,General Admission,170");
            writer.newLine();
            // Too few fields for a RIDE record.
            writer.write("ATTRACTION,RIDE,R-40,Broken Ride,Coaster");
            writer.newLine();
            // Too few fields for a SHOW record.
            writer.write("ATTRACTION,SHOW,S-40,Broken Show,Troupe");
            writer.newLine();
            writer.write("ATTRACTION,RIDE,R-41,Working Ride,Coaster,2");
            writer.newLine();
            writer.write("OPERATOR,3001,Sam Lee,34,Ride Operator");
            writer.newLine();
            writer.write("QUEUE,1001,Alice Chen,22,General Admission,165");
            writer.newLine();
            // Too few fields for a QUEUE record.
            writer.write("QUEUE,oops");
            writer.newLine();
            writer.write("HISTORY,1002,Ben Okafor,25,Student,178");
            writer.newLine();
            // A tag the loader does not recognise.
            writer.write("ALIEN,unknown record");
            writer.newLine();
            // A value that is not a number.
            writer.write("QUEUE,1003,Chloe Martin,not-a-number,General Admission,170");
            writer.newLine();
            System.out.println("[SAVE] wrote a corrupted test file to " + fileName);
        } catch (IOException exception) {
            System.out.println("[SAVE] could not write the corrupted test file to " + fileName);
        }
    }

    /**
     * @return {@code true} when both attractions have the same operator, or
     *         neither has one
     */
    private static boolean sameOperator(Attraction first, Attraction second) {
        Staff left = first.getOperator();
        Staff right = second.getOperator();
        if (left == null) {
            return right == null;
        }
        return right != null
                && left.getId().equals(right.getId())
                && left.getName().equals(right.getName());
    }

    /**
     * @return {@code true} when both lists hold the same visitors in the same
     *         order, including their details
     */
    private static boolean sameVisitors(List<Visitor> first, List<Visitor> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int index = 0; index < first.size(); index++) {
            Visitor left = first.get(index);
            Visitor right = second.get(index);
            if (!left.equals(right)
                    || !left.getName().equals(right.getName())
                    || left.getAge() != right.getAge()
                    || !left.getTicketType().equals(right.getTicketType())
                    || left.getHeightCm() != right.getHeightCm()) {
                return false;
            }
        }
        return true;
    }
}
