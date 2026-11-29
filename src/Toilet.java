/**
 * A toilet block: a park facility, not an attraction.
 *
 * <p>A toilet has nothing in common with a ride — it serves nobody, it has no
 * waiting line and no operator — and yet it has to be inspected for safety
 * just like a ride does. So it is not part of the {@link Attraction} family; it
 * implements {@link Inspectable} on its own, and shares the inspection
 * bookkeeping with {@link Ride} through an {@link InspectionRecord}. The same
 * shape will do for the car parks and first-aid stations that come later.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** Shortest facility identifier accepted. */
    private static final int MIN_ID_LENGTH = 3;

    /** The identifier of this facility, for example "F301". */
    private final String facilityId;

    /** Where in the park this facility is. */
    private final String location;

    /** Shared inspection bookkeeping: closed while inspecting, plus result. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Creates a toilet block.
     *
     * @param facilityId the identifier of the facility, letters and digits
     * @param location   where in the park the facility is
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Toilet(String facilityId, String location) {
        if (facilityId == null || facilityId.trim().length() < MIN_ID_LENGTH) {
            throw new IllegalArgumentException(
                    "a facility identifier needs at least " + MIN_ID_LENGTH
                            + " characters");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("a facility location is required");
        }
        this.facilityId = facilityId.trim().toUpperCase();
        this.location = location.trim();
    }

    /**
     * Returns the identifier of this facility.
     *
     * @return the identifier
     */
    public String getFacilityId() {
        return facilityId;
    }

    /**
     * Returns where in the park this facility is.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns a description of this facility for the inspection log.
     *
     * @return a description such as "toilet block F301 (North Gate)"
     */
    @Override
    public String getInspectionTargetName() {
        return "toilet block " + facilityId + " (" + location + ")";
    }

    /**
     * Closes this facility for the duration of an inspection.
     */
    @Override
    public void beginInspection() {
        inspection.begin(getInspectionTargetName());
    }

    /**
     * Records the outcome of the inspection under way.
     *
     * @param outcome a short description of the result
     */
    @Override
    public void recordInspection(String outcome) {
        inspection.record(outcome);
    }

    /**
     * Reopens this facility when the inspection is finished.
     */
    @Override
    public void endInspection() {
        inspection.end(getInspectionTargetName());
    }

    /**
     * Reports whether this facility is closed for inspection.
     *
     * @return true while the facility may not be used
     */
    @Override
    public boolean isClosed() {
        return inspection.isInProgress();
    }

    /**
     * Returns a description of the current state of this facility.
     *
     * @return "open" or "closed for inspection", with the last result
     */
    @Override
    public String getStatus() {
        if (inspection.isInProgress()) {
            return "closed for inspection";
        }
        return "open (last inspection: " + inspection.getLastResult() + ")";
    }

    /**
     * Returns the outcome of the most recent inspection of this facility.
     *
     * @return the last recorded outcome, or "never inspected"
     */
    @Override
    public String getLastInspectionResult() {
        return inspection.getLastResult();
    }

    /**
     * Returns all of the details of this facility on one line.
     *
     * @return the identifier, location and status
     */
    @Override
    public String toString() {
        return "Toilet " + facilityId + " | " + location + " | " + getStatus();
    }
}
