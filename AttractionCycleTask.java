import java.util.Objects;

/**
 * The unit of work handed to a worker thread in Part 8: run a fixed number of
 * cycles on one attraction and add whatever it serves to the shared park-wide
 * tally.
 */
public class AttractionCycleTask implements Runnable {

    private final Attraction attraction;
    private final int cycles;
    private final VisitorTally tally;
    private final long pauseMillis;

    /**
     * @param attraction  the attraction this task operates
     * @param cycles      how many cycles to attempt
     * @param tally       the shared park-wide tally to update
     * @param pauseMillis a short pause between cycles so the output shows the
     *                    attractions genuinely running at the same time
     */
    public AttractionCycleTask(Attraction attraction, int cycles, VisitorTally tally, long pauseMillis) {
        this.attraction = Objects.requireNonNull(attraction, "attraction must not be null");
        if (cycles < 0) {
            throw new IllegalArgumentException("cycles must not be negative");
        }
        this.tally = Objects.requireNonNull(tally, "tally must not be null");
        this.cycles = cycles;
        this.pauseMillis = pauseMillis;
    }

    @Override
    public void run() {
        String thread = Thread.currentThread().getName();
        System.out.println("[THREAD] " + thread + " started " + attraction.getName());
        try {
            for (int cycle = 0; cycle < cycles; cycle++) {
                int served = attraction.runCycle();
                if (served > 0) {
                    tally.addServed(served);
                }
                if (pauseMillis > 0) {
                    Thread.sleep(pauseMillis);
                }
            }
        } catch (InterruptedException exception) {
            // Restore the interrupt flag so the caller can notice the request.
            Thread.currentThread().interrupt();
            System.out.println("[THREAD] " + thread + " was interrupted while running "
                    + attraction.getName());
        }
        System.out.println("[THREAD] " + thread + " finished " + attraction.getName());
    }
}
