/**
 * The bookkeeping behind an inspection: whether one is under way, and what the
 * last one found.
 *
 * <p>{@link Ride} and {@link Toilet} are unrelated types — one is an
 * attraction, the other is a facility — but both have to be closed while an
 * inspection is under way and both have to remember the result. They cannot
 * share a superclass, because a ride already has one, so they share this small
 * object instead (composition rather than inheritance) and each delegates its
 * inspection methods to it. The rule "closed while inspecting, open again
 * afterwards" is therefore written once.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
final class InspectionRecord {

    /** What is reported before an item has ever been inspected. */
    private static final String NEVER_INSPECTED = "never inspected";

    /** True between {@link #begin(String)} and {@link #end(String)}. */
    private boolean inProgress;

    /** The outcome of the most recent completed inspection. */
    private String lastResult = NEVER_INSPECTED;

    /**
     * Marks the start of an inspection and closes the item being inspected.
     *
     * @param targetName a description of the item, used in the log
     */
    void begin(String targetName) {
        if (inProgress) {
            System.out.println("[INSPECTION] " + targetName
                    + " is already being inspected, ignoring the second request");
            return;
        }
        inProgress = true;
        System.out.println("[INSPECTION] " + targetName
                + " is now CLOSED while the inspection is under way");
    }

    /**
     * Records the outcome of the inspection in progress.
     *
     * @param outcome a short description of the result
     */
    void record(String outcome) {
        if (!inProgress) {
            System.out.println("[INSPECTION] no inspection is under way, "
                    + "so there is nothing to record");
            return;
        }
        String trimmed = outcome == null ? "" : outcome.trim();
        lastResult = trimmed.isEmpty() ? "no result recorded" : trimmed;
        System.out.println("[INSPECTION] result recorded: " + lastResult);
    }

    /**
     * Marks the end of an inspection and reopens the item.
     *
     * @param targetName a description of the item, used in the log
     */
    void end(String targetName) {
        if (!inProgress) {
            System.out.println("[INSPECTION] no inspection is under way on "
                    + targetName);
            return;
        }
        inProgress = false;
        System.out.println("[INSPECTION] " + targetName + " is OPEN again");
    }

    /**
     * Reports whether an inspection is currently under way.
     *
     * @return true while the item must stay closed
     */
    boolean isInProgress() {
        return inProgress;
    }

    /**
     * Returns the outcome of the most recent inspection.
     *
     * @return the last recorded outcome, or "never inspected"
     */
    String getLastResult() {
        return lastResult;
    }

    /**
     * Puts the record back into a state that was saved earlier, used when a
     * backup is loaded. No message is printed: the caller reports the restore
     * as a whole.
     *
     * @param closed     whether the item was closed when it was saved
     * @param lastResult the outcome of its last inspection
     */
    void restore(boolean closed, String lastResult) {
        this.inProgress = closed;
        if (lastResult != null && !lastResult.trim().isEmpty()) {
            this.lastResult = lastResult.trim();
        }
    }
}
