/**
 * A show: the kind of attraction that performs whether or not anybody is
 * waiting.
 *
 * <p>A show shares all of the attraction machinery — identifier, name, waiting
 * line, history, operator — with a ride, and gets it from {@link Attraction}.
 * What it adds is what a performance has: how long it runs for, and the venue
 * it is staged in. A show is not inspectable: there is nothing mechanical on a
 * stage that a staff member has to shut down and check.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class Show extends Attraction {

    /** Shortest performance accepted, in minutes. */
    private static final int MIN_DURATION_MINUTES = 5;

    /** Longest performance accepted, in minutes. */
    private static final int MAX_DURATION_MINUTES = 240;

    /** How long one performance runs for, in minutes. */
    private final int durationMinutes;

    /** Where the performance is staged, for example "Big Top". */
    private final String venue;

    /**
     * Creates a show.
     *
     * @param attractionId        the unique identifier, letters and digits
     * @param name                the name visitors know it by
     * @param maxVisitorsPerCycle how many visitors one performance admits
     * @param durationMinutes     how long one performance runs for
     * @param venue               where the performance is staged
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Show(String attractionId, String name, int maxVisitorsPerCycle,
                int durationMinutes, String venue) {
        super(attractionId, name, maxVisitorsPerCycle);
        this.durationMinutes = checkDuration(durationMinutes);
        this.venue = checkVenue(venue);
    }

    /**
     * Returns how long one performance runs for.
     *
     * @return the duration in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Returns where the performance is staged.
     *
     * @return the venue
     */
    public String getVenue() {
        return venue;
    }

    /**
     * Returns the kind of attraction this is.
     *
     * @return "Show"
     */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /**
     * Returns why this show cannot perform right now, or null when it can. A
     * show needs an operator and nothing else: the house may be empty and the
     * performance still goes ahead.
     *
     * @return a printable reason, or null when a cycle may run
     */
    @Override
    protected String checkReadiness() {
        if (getOperator() == null) {
            return "no operator has been assigned";
        }
        return null;
    }

    /**
     * Describes admitting one visitor to the performance.
     *
     * @param visitor the visitor being admitted
     * @return a description of the admission
     */
    @Override
    protected String describeServing(Visitor visitor) {
        return "admitted " + visitor.getName() + " (ID " + visitor.getId()
                + ") to the performance in the " + venue;
    }

    /**
     * Returns all of the details of this show on one line.
     *
     * @return the shared details plus the duration and venue
     */
    @Override
    public String toString() {
        return super.toString() + " | " + durationMinutes + " minutes"
                + " | " + venue;
    }

    /**
     * Validates the length of a performance.
     *
     * @param durationMinutes the length to check
     * @return the same length
     * @throws IllegalArgumentException if the length is outside the accepted
     *                                  range
     */
    private static int checkDuration(int durationMinutes) {
        if (durationMinutes < MIN_DURATION_MINUTES
                || durationMinutes > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException(
                    "a show must run for between " + MIN_DURATION_MINUTES
                            + " and " + MAX_DURATION_MINUTES
                            + " minutes, got " + durationMinutes);
        }
        return durationMinutes;
    }

    /**
     * Validates the venue of a performance.
     *
     * @param venue the venue to check
     * @return the venue with surrounding space removed
     * @throws IllegalArgumentException if the venue is missing or blank
     */
    private static String checkVenue(String venue) {
        if (venue == null) {
            throw new IllegalArgumentException("a venue is required");
        }
        String trimmed = venue.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("a venue cannot be blank");
        }
        return trimmed;
    }
}
