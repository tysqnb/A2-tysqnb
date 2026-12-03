/**
 * Runs one attraction's cycles on a worker thread. This is what Part 8 hands to
 * the thread pool.
 *
 * <p>A pool only wants something with a {@link #run()} method, which is
 * {@link Runnable}. The job is the same whether it is a ride or a show, since
 * both are {@link Attraction} here, so one runner covers every attraction in
 * the park.</p>
 *
 * <p>After each cycle it adds those seats to the park's one total. Three of
 * these run at once, and that is why the total is an {@code AtomicInteger} and
 * not an {@code int}. With a plain int, two threads can read the same value,
 * both add, and one of the two additions disappears.</p>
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
