import java.util.Comparator;

/**
 * Sorts visitors by name, and by age when two of them share a name.
 *
 * <p>Part 4 wants a second order for the history that has nothing to do with
 * age. Visitor already implements {@link Comparable} by age, and a class
 * cannot have two natural orders, so the second one has to come from outside as
 * a {@link Comparator}. That is all this class is.</p>
 *
 * <p>Name on its own is not enough to sort by, because two different people can
 * be called Chloe Adams. Age splits that, and the ID splits the last of it, so
 * the same list prints in the same order every time.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then by age, then by identifier.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number, zero or a positive number as the first visitor
     *         sorts before, the same as, or after the second one
     * @throws NullPointerException if either visitor is null
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        if (first == null || second == null) {
            throw new NullPointerException("cannot compare a visitor with null");
        }
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byAge = Integer.compare(first.getAge(), second.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return first.getId().compareTo(second.getId());
    }
}
