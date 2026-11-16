package org.howard.edu.lsp.assignment6;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Represents a mathematical set of unique integers.
 *
 * <p>The elements are kept in ascending numerical order. Operations that
 * produce a set return a separate, independently modifiable {@code IntegerSet}
 * without changing either operand.</p>
 */
public class IntegerSet {
    private final NavigableSet<Integer> elements;

    /** Creates an empty integer set. */
    public IntegerSet() {
        elements = new TreeSet<>();
    }

    /** Removes every element from this set. */
    public void clear() {
        elements.clear();
    }

    /** @return the number of distinct elements in the set */
    public int length() {
        return elements.size();
    }

    /**
     * Tests element equality without regard to insertion order.
     * @param b the other integer set
     * @return true if both sets have the same elements
     */
    public boolean equals(IntegerSet b) {
        return b != null && elements.equals(b.elements);
    }

    /** Compares this set to another object for equality. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof IntegerSet)) {
            return false;
        }
        return equals((IntegerSet) other);
    }

    /** Returns the hash code consistent with element equality. */
    @Override
    public int hashCode() {
        return elements.hashCode();
    }

    /** Checks whether the set contains an integer. */
    public boolean contains(int value) {
        return elements.contains(value);
    }

    /** Returns the largest value, or throws for an empty set. */
    public int largest() {
        if (elements.isEmpty()) {
            throw new IllegalStateException("Cannot find the largest element of an empty set.");
        }
        return elements.last();
    }

    /** Returns the smallest value, or throws for an empty set. */
    public int smallest() {
        if (elements.isEmpty()) {
            throw new IllegalStateException("Cannot find the smallest element of an empty set.");
        }
        return elements.first();
    }

    /** Adds a value if it is not present. */
    public void add(int item) {
        elements.add(item);
    }

    /** Removes a value if it is present. */
    public void remove(int item) {
        elements.remove(item);
    }

    /** Returns a new set with elements from either input. */
    public IntegerSet union(IntegerSet b) {
        IntegerSet result = copy();
        result.elements.addAll(b.elements);
        return result;
    }

    /** Returns a new set with elements shared by the inputs. */
    public IntegerSet intersect(IntegerSet b) {
        IntegerSet result = copy();
        result.elements.retainAll(b.elements);
        return result;
    }

    /** Returns a new set with elements in this set but not b. */
    public IntegerSet diff(IntegerSet b) {
        IntegerSet result = copy();
        result.elements.removeAll(b.elements);
        return result;
    }

    /** Returns a new set with elements in b but not this set (b minus this). */
    public IntegerSet complement(IntegerSet b) {
        IntegerSet result = b.copy();
        result.elements.removeAll(elements);
        return result;
    }

    /** Returns true when every member of this set is in b. */
    public boolean isSubsetOf(IntegerSet b) {
        return b.elements.containsAll(elements);
    }

    /** Returns true when this set and b share no integers. */
    public boolean isDisjoint(IntegerSet b) {
        for (int element : elements) {
            if (b.elements.contains(element)) {
                return false;
            }
        }
        return true;
    }

    /** Returns a new set with elements belonging to exactly one operand. */
    public IntegerSet symmetricDiff(IntegerSet b) {
        IntegerSet result = copy();
        for (int element : b.elements) {
            if (!result.elements.add(element)) {
                result.elements.remove(element);
            }
        }
        return result;
    }

    /** Returns true if this set has no members. */
    public boolean isEmpty() {
        return elements.isEmpty();
    }

    /** Returns ascending, comma-space separated elements in square brackets. */
    @Override
    public String toString() {
        return elements.toString();
    }

    /** Creates a distinct, independently mutable copy of this set. */
    private IntegerSet copy() {
        IntegerSet result = new IntegerSet();
        result.elements.addAll(elements);
        return result;
    }
}