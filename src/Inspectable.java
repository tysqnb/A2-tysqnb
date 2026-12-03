/**
 * Anything staff have to inspect for safety now and then.
 *
 * <p>A ride is an attraction and needs inspecting. A show is an attraction and
 * does not. A toilet is not an attraction at all and still needs inspecting,
 * and so will the car parks and first-aid stations later. The only thing those
 * types have in common is that a staff member can walk up to them with a
 * clipboard, so it is an interface and not a superclass. Forcing a toilet into
 * the attraction family to reuse one method would have been much worse.</p>
 *
 * <p>Only the shared bits are in here. Report what you are, close while the
 * check is happening, record the result, open again, say what state you are
 * in. Nothing about serving visitors, because a toilet has no answer to that.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Returns a short description of this item, used in the inspection log so
     * that the console says what is being inspected.
     *
     * @return a description such as "ride Thunder Run (R101)"
     */
    String getInspectionTargetName();

    /**
     * Closes this item so that it cannot be used while the inspection is under
     * way.
     */
    void beginInspection();

    /**
     * Records the outcome of the inspection.
     *
     * @param outcome a short description of the result, for example "passed"
     */
    void recordInspection(String outcome);

    /**
     * Reopens this item now that the inspection has finished.
     */
    void endInspection();

    /**
     * Reports whether this item is currently closed.
     *
     * @return true while the item may not be used
     */
    boolean isClosed();

    /**
     * Returns a readable description of the current state of this item.
     *
     * @return the current status, for example "open" or "closed for inspection"
     */
    String getStatus();

    /**
     * Returns the outcome of the most recent inspection.
     *
     * @return the last recorded outcome, or a note that it has never been
     *         inspected
     */
    String getLastInspectionResult();
}
