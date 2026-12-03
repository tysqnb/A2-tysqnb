import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The whole park: every attraction in it, and the totals management wants
 * across all of them.
 *
 * <p>The park holds its attractions in a {@link Map} keyed by the attraction's
 * identifier, so finding one by its identifier is a single lookup rather than a
 * walk through the whole collection. The map is a {@link LinkedHashMap}, which
 * looks an identifier up just as quickly as a plain {@code HashMap} but also
 * remembers the order the attractions were registered in: reports and the
 * backup file then come out in a stable order instead of a different one each
 * run.</p>
 *
 * <p>Counting the visitors the park admitted over the day is a different job
 * from counting an attraction's visits. One attraction may serve the same
 * visitor twice and that is two visits, so its history is a {@link List}. The
 * park, however, wants each person counted once, whichever attractions they
 * went to, so it unites every history in a {@link Set} and lets the set's
 * uniqueness rule do the work.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class Park {

    /** Name used when the caller does not name the park. */
    public static final String DEFAULT_NAME = "Unnamed Park";

    /** The name of the park. */
    private final String parkName;

    /** Every attraction in the park, keyed by its identifier. */
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();

    /**
     * The single park-wide count of visitors served, kept up to date by every
     * attraction as it runs. Atomic because Part 8 has several threads adding
     * to it at once.
     */
    private final AtomicInteger servedAcrossPark = new AtomicInteger();

    /**
     * Creates a park with the default name.
     */
    public Park() {
        this(DEFAULT_NAME);
    }

    /**
     * Creates a park with a name.
     *
     * @param parkName the name of the park
     * @throws IllegalArgumentException if the name is missing or blank
     */
    public Park(String parkName) {
        if (parkName == null || parkName.trim().isEmpty()) {
            throw new IllegalArgumentException("a park name is required");
        }
        this.parkName = parkName.trim();
    }

    /**
     * Returns the name of the park.
     *
     * @return the park name
     */
    public String getParkName() {
        return parkName;
    }

    /**
     * Adds an attraction to the park. Identifiers have to be unique, so an
     * attraction whose identifier is already taken is refused rather than
     * quietly replacing the one that is already there.
     *
     * @param attraction the attraction to add
     * @return true when the attraction was added
     * @throws IllegalArgumentException if the attraction is null
     */
    public boolean register(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("an attraction is required");
        }
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            System.out.println("[PARK] cannot register " + attraction.getName()
                    + ": identifier " + id + " already belongs to "
                    + attractions.get(id).getName());
            return false;
        }
        attractions.put(id, attraction);
        System.out.println("[PARK] registered " + attraction.getAttractionType()
                + " " + id + " \"" + attraction.getName() + "\"");
        return true;
    }

    /**
     * Returns an attraction by its identifier without printing anything. This
     * is what the storage class uses while loading a backup, where a message
     * for every line would bury the messages that matter.
     *
     * @param attractionId the identifier to look for
     * @return the attraction, or null when the park has none with that
     *         identifier
     */
    public Attraction getAttraction(String attractionId) {
        if (attractionId == null) {
            return null;
        }
        return attractions.get(attractionId.trim().toUpperCase());
    }

    /**
     * Finds an attraction by its identifier.
     *
     * @param attractionId the identifier to look for
     * @return the attraction, or null when the park has none with that
     *         identifier
     */
    public Attraction findById(String attractionId) {
        if (attractionId == null) {
            System.out.println("[PARK] no identifier given, so nothing was found");
            return null;
        }
        Attraction found = getAttraction(attractionId);
        if (found == null) {
            System.out.println("[PARK] no attraction has the identifier "
                    + attractionId);
        } else {
            System.out.println("[PARK] " + found.getAttractionId() + " is "
                    + found.getAttractionType() + " \"" + found.getName() + "\"");
        }
        return found;
    }

    /**
     * Reports how many seats an attraction has served today. The same visitor
     * attending twice counts twice, because they took two seats.
     *
     * @param attractionId the identifier of the attraction
     * @return the number of visits recorded, or -1 when there is no such
     *         attraction
     */
    public int seatsServed(String attractionId) {
        Attraction attraction = findById(attractionId);
        if (attraction == null) {
            return -1;
        }
        return attraction.getHistoryCount();
    }

    /**
     * Reports the seats served by every attraction in the park.
     */
    public void displaySeatsServed() {
        if (attractions.isEmpty()) {
            System.out.println("[PARK] there are no attractions in " + parkName);
            return;
        }
        System.out.println("[PARK] seats served in " + parkName + ":");
        for (Attraction attraction : attractions.values()) {
            System.out.println("  " + attraction.getAttractionId() + " "
                    + attraction.getName() + ": " + attraction.getHistoryCount()
                    + " seat(s), " + attraction.getWaitingCount() + " still waiting");
        }
    }

    /**
     * Reports how many different visitors the park has served today, counting a
     * visitor who went to several attractions only once.
     *
     * @return the number of distinct visitors across every attraction
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            // addAll keeps only one copy of each visitor, because a HashSet
            // asks the visitor whether it is equal to one it already holds.
            distinct.addAll(attraction.getHistory());
        }
        return distinct.size();
    }

    /**
     * Prints what the park knows: every attraction, the seats each has served,
     * and the number of distinct visitors admitted.
     */
    public void displaySummary() {
        System.out.println();
        System.out.println("[PARK] summary for " + parkName);
        displaySeatsServed();
        System.out.println("[PARK] distinct visitors admitted today: "
                + countDistinctVisitors());
    }

    /**
     * Returns the attractions in the park, in the order they were registered.
     *
     * @return a new list of the attractions
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Returns how many attractions the park holds.
     *
     * @return the number of attractions
     */
    public int size() {
        return attractions.size();
    }

    /**
     * Adds to the park-wide total of visitors served. Several attractions call
     * this at the same time from different threads, so the total is an
     * {@link AtomicInteger}: its {@code addAndGet} is one indivisible step,
     * whereas {@code total = total + seats} on a plain field is three steps
     * that another thread can interrupt between the read and the write.
     *
     * @param seats how many visitors have just been served, which may be zero
     */
    public void addServed(int seats) {
        if (seats > 0) {
            servedAcrossPark.addAndGet(seats);
        }
    }

    /**
     * Returns the park-wide total of visitors served so far.
     *
     * @return the number of visitors served across every attraction
     */
    public int getServedAcrossPark() {
        return servedAcrossPark.get();
    }
}
