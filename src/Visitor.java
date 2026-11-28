/**
 * A visitor to the park: somebody who queues for attractions and takes part in
 * them.
 *
 * <p>A visitor is a {@link Person} plus the kind of ticket they hold, which is
 * the extra information the park needs to know about them. Visitors are
 * ordered by age, because the brief asks for it and because an age order is
 * what management wants when reviewing who an attraction has served. Ties are
 * broken by name and then by identifier so that the order is total and
 * repeatable: two visitors of the same age never swap places between runs.</p>
 *
 * <p>Two visitor objects are the same person when they carry the same
 * identifier. That is what {@link #equals(Object)} and {@link #hashCode()}
 * express, and it is what lets a hash-based collection such as
 * {@link java.util.HashSet} recognise a repeat visitor instead of counting
 * them twice.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket used when the caller does not say which one was bought. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    /** Shortest ticket name accepted. */
    private static final int MIN_TICKET_LENGTH = 3;

    /** The kind of ticket this visitor holds. */
    private final String ticketType;

    /**
     * Creates a visitor with the default ticket type. This is the constructor
     * for the common case where the ticket does not matter to the caller.
     *
     * @param id   the visitor's identifier, digits only
     * @param name the visitor's full name
     * @param age  the visitor's age in years
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /**
     * Creates a visitor with an explicit ticket type.
     *
     * @param id         the visitor's identifier, digits only
     * @param name       the visitor's full name
     * @param age        the visitor's age in years
     * @param ticketType the kind of ticket held, for example "Day Pass"
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = checkTicketType(ticketType);
    }

    /**
     * Returns the ticket this visitor holds.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, youngest first. Visitors of the same age are
     * ordered by name and then by identifier, so the ordering is total.
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number as this visitor is
     *         younger than, the same age as, or older than the other one
     * @throws NullPointerException if the other visitor is null
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new NullPointerException("cannot compare a visitor with null");
        }
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        int byName = getName().compareToIgnoreCase(other.getName());
        if (byName != 0) {
            return byName;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Two visitors are the same person when their identifiers match. The
     * identifier is the only piece of information the park treats as unique,
     * so nothing else is compared.
     *
     * @param other the object to compare with
     * @return true when the other object is a visitor with the same identifier
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        return getId().equals(((Visitor) other).getId());
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}: two
     * visitors that are equal therefore share a hash code, which is what
     * hash-based collections rely on.
     *
     * @return the hash code of the identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * Returns all of the details of this visitor on one line.
     *
     * @return the identifier, name, age and ticket
     */
    @Override
    public String toString() {
        return "Visitor " + super.toString() + " | ticket " + ticketType;
    }

    /**
     * Validates a ticket type, trimming surrounding space and rejecting
     * blanks.
     *
     * @param ticketType the ticket type to check
     * @return the ticket type with surrounding space removed
     * @throws IllegalArgumentException if the ticket type is missing, blank or
     *                                  too short
     */
    private static String checkTicketType(String ticketType) {
        if (ticketType == null) {
            throw new IllegalArgumentException("a ticket type is required");
        }
        String trimmed = ticketType.trim();
        if (trimmed.length() < MIN_TICKET_LENGTH) {
            throw new IllegalArgumentException(
                    "a ticket type needs at least " + MIN_TICKET_LENGTH
                            + " characters, got \"" + ticketType + "\"");
        }
        return trimmed;
    }
}
