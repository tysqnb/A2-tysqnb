/**
 * Runs one attraction's cycles on a worker thread.
 *
 * <p>This is the piece of work handed to the thread pool in Part 8. It is a
 * {@link Runnable}, which is all a pool needs: an object with a
 * {@link #run()} method that does the job and returns nothing. The work is the
 * same whether the attraction is a ride or a show, because both are held here
 * as an {@link Attraction}, so one runner class is enough for the whole
 * park.</p>
 *
 * <p>After every cycle the runner adds the seats it just served to the park's
 * single park-wide total. Several runners do that at the same time, which is
 * exactly why that total is an {@code AtomicInteger} rather than an
 * {@code int}: read, add and write have to happen as one indivisible step, or
 * two threads can read the same value and one of the two updates is lost.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class AttractionRunner implements Runnable {

    /** The park whose shared total is kept up to date. */
    private final Park park;

    /** The attraction this runner operates. */
    private final Attraction attraction;

    /** How many cycles to run before stopping. */
    private final int cycles;

    /**
     * Creates a runner for one attraction.
     *
     * @param park       the park holding the shared total
     * @param attraction the attraction to run
     * @param cycles     how many cycles to run, at least one
     * @throws IllegalArgumentException if the park or attraction is null, or
     *                                  the number of cycles is not positive
     */
    public AttractionRunner(Park park, Attraction attraction, int cycles) {
        if (park == null) {
            throw new IllegalArgumentException("a park is required");
        }
        if (attraction == null) {
            throw new IllegalArgumentException("an attraction is required");
        }
        if (cycles < 1) {
            throw new IllegalArgumentException("at least one cycle is required");
        }
        this.park = park;
        this.attraction = attraction;
        this.cycles = cycles;
    }

    /**
     * Runs the cycles for this attraction and keeps the park's total up to
     * date. Called by the thread pool, not by the main program.
     */
    @Override
    public void run() {
        String worker = Thread.currentThread().getName();
        System.out.println("[RUNNER] " + worker + " starts "
                + attraction.getAttractionId() + " for " + cycles + " cycle(s)");

        int servedByThisRunner = 0;
        for (int cycle = 1; cycle <= cycles; cycle++) {
            int seatsThisCycle = attraction.runCycle();
            servedByThisRunner += seatsThisCycle;

            // The one line where every runner touches the same variable.
            park.addServed(seatsThisCycle);
            System.out.println("[RUNNER] " + worker + " finished cycle " + cycle
                    + " of " + attraction.getAttractionId() + " with "
                    + seatsThisCycle + " visitor(s); park total is now "
                    + park.getServedAcrossPark());
        }

        System.out.println("[RUNNER] " + worker + " is done with "
                + attraction.getAttractionId() + ": " + servedByThisRunner
                + " visitor(s) in " + cycles + " cycle(s)");
    }
}
