import java.util.Comparator;

/**
 * Orders visitors by name, and then by age for visitors who share a name.
 *
 * <p>The brief asks for a second way of ordering the visit history that is
 * independent of the age order built into the visitor class. {@code Visitor}
 * already implements {@link Comparable} so that its objects sort by age; the
 * only way to have a second, unrelated order as well is to supply a
 * {@link Comparator} from outside, which is what this class is for.</p>
 *
 * <p>Name alone is not enough to order by: two different visitors can be
 * called the same thing. Age breaks that tie, and the identifier breaks the
 * remaining one, so the ordering is total and the same list prints in the same
 * order every time.</p>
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
