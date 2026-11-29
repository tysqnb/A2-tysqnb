/**
 * The contract shared by everything in the park that staff must inspect for
 * safety from time to time.
 *
 * <p>A ride is an attraction and needs inspecting; a show is an attraction and
 * does not; a toilet is not an attraction at all and yet still needs
 * inspecting, and so will the car parks and first-aid stations added later.
 * Those types have nothing in common except that a person can walk up to them
 * with a clipboard, so the common ground is expressed here as an interface
 * rather than forced into the attraction family.</p>
 *
 * <p>Only the things every inspectable item can do belong here: report what it
 * is, be closed while the inspection is under way, record the outcome, be
 * reopened afterwards, and say what state it is in. Anything to do with
 * serving visitors is deliberately absent, because a toilet would have no
 * sensible answer.</p>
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
