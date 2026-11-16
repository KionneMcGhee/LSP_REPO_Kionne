package org.howard.edu.lsp.assignment6;
 
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
 
/**
 * Assignment 6: JUnit 5 tests for IntegerSet.
 *
 * Each test contains behavioral assertions and is independently executable.
 */
public class IntegerSetTest {
 
    // ===== clear() =====
 
    /**
     * Create a populated set; call clear(); assert that it is empty and its length is zero.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testClearClearsPopulatedSet() {
        IntegerSet numbers = set(-4, 0, 9);
        numbers.clear();
        assertTrue(numbers.isEmpty());
        assertEquals(0, numbers.length());
        assertEquals("[]", numbers.toString());
    }
 
    /**
     * Clear an already empty set; verify it remains empty.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testClearClearsEmptySet() {
        IntegerSet numbers = new IntegerSet();
        numbers.clear();
        assertTrue(numbers.isEmpty());
        assertEquals(0, numbers.length());
        assertEquals("[]", numbers.toString());
    }
 
    // ===== length() =====
 
    /**
     * Add repeated and unique integers; assert the number of distinct elements.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLengthCountsUniqueElements() {
        IntegerSet numbers = set(4, -3, 4, 0, -3, 9, 9);
        assertEquals(4, numbers.length());
        assertEquals("[-3, 0, 4, 9]", numbers.toString());
    }
 
    /**
     * Verify a new empty set has length zero.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLengthEmptySetLength() {
        IntegerSet numbers = new IntegerSet();
        assertEquals(0, numbers.length());
    }
 
    // ===== equals() =====
 
    /**
     * Construct sets with identical elements in different insertion orders; assert equality.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsIgnoresInsertionOrder() {
        IntegerSet first = set(3, -1, 0, 7);
        IntegerSet second = set(7, 0, 3, -1);
        assertNotSame(first, second);
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
    }
 
    /**
     * Construct sets of equal length with different elements; assert inequality.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsDetectsDifferentContents() {
        IntegerSet first = set(1, 2, 3);
        IntegerSet second = set(1, 2, 4);
        assertEquals(first.length(), second.length());
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
    }
 
    /**
     * Verify two separately constructed empty sets compare equal.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsEmptySetsEqual() {
        IntegerSet first = new IntegerSet();
        IntegerSet second = new IntegerSet();
        assertNotSame(first, second);
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
    }
 
    /**
     * Verify a set equals itself and differs from a set of another size.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsSameObjectAndDifferentSizes() {
        IntegerSet first = set(-1, 2);
        IntegerSet second = set(-1);
        assertTrue(first.equals(first));
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
    }
 
    // ===== contains() =====
 
    /**
     * Verify contains() is true for a present element and false for an absent one.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testContainsPresentAndAbsent() {
        IntegerSet numbers = set(-3, 0, 9);
        assertTrue(numbers.contains(-3));
        assertTrue(numbers.contains(0));
        assertFalse(numbers.contains(8));
    }
 
    /**
     * Verify an empty set does not contain an arbitrary integer.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testContainsEmptySetContainsNothing() {
        IntegerSet numbers = new IntegerSet();
        assertFalse(numbers.contains(0));
        assertFalse(numbers.contains(Integer.MIN_VALUE));
    }
 
    // ===== largest() =====
 
    /**
     * Verify largest() returns the maximum across negative, zero, and positive values.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLargestNegativeAndPositiveValues() {
        IntegerSet numbers = set(-20, -5, 0, 13);
        assertEquals(13, numbers.largest());
        assertEquals("[-20, -5, 0, 13]", numbers.toString());
    }
 
    /**
     * Use assertThrows() to verify IllegalStateException for an empty set.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLargestEmptySetThrowsException() {
        IntegerSet numbers = new IntegerSet();
        assertThrows(IllegalStateException.class, () -> numbers.largest());
    }
 
    // ===== smallest() =====
 
    /**
     * Verify smallest() returns the minimum across negative, zero, and positive values.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSmallestNegativeAndPositiveValues() {
        IntegerSet numbers = set(20, -5, 0, 13);
        assertEquals(-5, numbers.smallest());
        assertEquals("[-5, 0, 13, 20]", numbers.toString());
    }
 
    /**
     * Use assertThrows() to verify IllegalStateException for an empty set.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSmallestEmptySetThrowsException() {
        IntegerSet numbers = new IntegerSet();
        assertThrows(IllegalStateException.class, () -> numbers.smallest());
    }
 
    // ===== add() =====
 
    /**
     * Add the same integer repeatedly; verify only one copy exists.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testAddIgnoresDuplicates() {
        IntegerSet numbers = new IntegerSet();
        numbers.add(4);
        numbers.add(4);
        numbers.add(4);
        assertEquals(1, numbers.length());
        assertTrue(numbers.contains(4));
        assertEquals("[4]", numbers.toString());
    }
 
    /**
     * Add Integer.MIN_VALUE, Integer.MAX_VALUE, and zero; verify all are represented.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testAddHandlesIntegerBoundaries() {
        IntegerSet numbers = new IntegerSet();
        numbers.add(Integer.MAX_VALUE);
        numbers.add(Integer.MIN_VALUE);
        numbers.add(0);
        assertEquals(3, numbers.length());
        assertTrue(numbers.contains(Integer.MIN_VALUE));
        assertTrue(numbers.contains(Integer.MAX_VALUE));
        assertTrue(numbers.contains(0));
        assertEquals("[-2147483648, 0, 2147483647]", numbers.toString());
    }
 
    // ===== remove() =====
 
    /**
     * Remove a present element; verify it is absent and others remain.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testRemoveRemovesExistingElement() {
        IntegerSet numbers = set(1, 2, 3);
        numbers.remove(2);
        assertFalse(numbers.contains(2));
        assertTrue(numbers.contains(1));
        assertTrue(numbers.contains(3));
        assertEquals(2, numbers.length());
        assertEquals("[1, 3]", numbers.toString());
    }
 
    /**
     * Remove an absent element; verify the set is unchanged.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testRemoveIgnoresAbsentElement() {
        IntegerSet numbers = set(-1, 2, 5);
        numbers.remove(999);
        assertEquals(3, numbers.length());
        assertEquals("[-1, 2, 5]", numbers.toString());
    }
 
    // ===== union() =====
 
    /**
     * Verify union() contains all distinct elements from two overlapping sets.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testUnionOverlappingSets() {
        IntegerSet first = set(-3, 0, 8);
        IntegerSet second = set(8, 11);
        IntegerSet result = first.union(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[-3, 0, 8, 11]", result.toString());
        assertEquals(4, result.length());
        assertEquals("[-3, 0, 8]", first.toString());
        assertEquals("[8, 11]", second.toString());
    }
 
    /**
     * Verify union with an empty set and with the same object.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testUnionEmptyAndSameOperand() {
        IntegerSet numbers = set(1, 2);
        IntegerSet empty = new IntegerSet();
        IntegerSet withEmpty = numbers.union(empty);
        IntegerSet withSelf = numbers.union(numbers);
        assertEquals("[1, 2]", withEmpty.toString());
        assertEquals("[1, 2]", withSelf.toString());
        assertNotSame(numbers, withEmpty);
        assertNotSame(numbers, withSelf);
        assertEquals("[1, 2]", numbers.toString());
        assertTrue(empty.isEmpty());
    }
 
    /**
     * Verify both inputs remain unchanged; modify the result and verify the inputs are still unchanged.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testUnionDoesNotMutateInputs() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 3);
        IntegerSet result = first.union(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[1, 2, 3]", result.toString());
        assertEquals("[1, 2]", first.toString());
        assertEquals("[2, 3]", second.toString());
        result.add(99);
        result.remove(2);
        assertEquals("[1, 3, 99]", result.toString());
        assertEquals("[1, 2]", first.toString());
        assertEquals("[2, 3]", second.toString());
    }
 
    // ===== intersect() =====
 
    /**
     * Verify intersection contains exactly the shared elements.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIntersectOverlappingSets() {
        IntegerSet first = set(-3, 0, 8);
        IntegerSet second = set(8, -3, 11);
        IntegerSet result = first.intersect(second);
        assertEquals("[-3, 8]", result.toString());
        assertEquals(2, result.length());
        assertEquals("[-3, 0, 8]", first.toString());
        assertEquals("[-3, 8, 11]", second.toString());
    }
 
    /**
     * Verify disjoint intersection is empty and self-intersection is unchanged.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIntersectDisjointAndSameOperand() {
        IntegerSet first = set(1, 2);
        IntegerSet other = set(3, 4);
        IntegerSet disjointResult = first.intersect(other);
        IntegerSet selfResult = first.intersect(first);
        assertTrue(disjointResult.isEmpty());
        assertEquals("[]", disjointResult.toString());
        assertEquals("[1, 2]", selfResult.toString());
        assertNotSame(first, selfResult);
        assertEquals("[1, 2]", first.toString());
    }
 
    /**
     * Modify the intersection result and verify both input sets remain unchanged.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testIntersectIndependentResult() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 3);
        IntegerSet result = first.intersect(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[2]", result.toString());
        result.remove(2);
        result.add(88);
        assertEquals("[88]", result.toString());
        assertEquals("[1, 2]", first.toString());
        assertEquals("[2, 3]", second.toString());
    }
 
    // ===== diff() =====
 
    /**
     * Verify A.diff(B) returns elements in A but not B, and distinguish direction.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testDiffDirectionMatters() {
        IntegerSet first = set(1, 2, 3);
        IntegerSet second = set(2, 3, 4);
        IntegerSet firstMinusSecond = first.diff(second);
        IntegerSet secondMinusFirst = second.diff(first);
        assertEquals("[1]", firstMinusSecond.toString());
        assertEquals("[4]", secondMinusFirst.toString());
        assertEquals("[1, 2, 3]", first.toString());
        assertEquals("[2, 3, 4]", second.toString());
    }
 
    /**
     * Verify difference with an empty set and difference with itself.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testDiffEmptyAndSameOperand() {
        IntegerSet numbers = set(1, 2);
        IntegerSet empty = new IntegerSet();
        assertEquals("[1, 2]", numbers.diff(empty).toString());
        assertEquals("[]", empty.diff(numbers).toString());
        IntegerSet selfResult = numbers.diff(numbers);
        assertEquals("[]", selfResult.toString());
        assertNotSame(numbers, selfResult);
        assertEquals("[1, 2]", numbers.toString());
    }
 
    /**
     * Modify the difference result and verify neither input changes.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testDiffIndependentResult() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 3);
        IntegerSet result = first.diff(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[1]", result.toString());
        result.remove(1);
        result.add(99);
        assertEquals("[99]", result.toString());
        assertEquals("[1, 2]", first.toString());
        assertEquals("[2, 3]", second.toString());
    }
 
    // ===== complement() =====
 
    /**
     * Verify A.complement(B) returns elements in B but not A.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testComplementReverseDifference() {
        IntegerSet first = set(1, 2, 3);
        IntegerSet second = set(2, 3, 4);
        assertEquals("[4]", first.complement(second).toString());
        assertEquals("[1]", second.complement(first).toString());
        assertEquals("[1, 2, 3]", first.toString());
        assertEquals("[2, 3, 4]", second.toString());
    }
 
    /**
     * Verify complement with an empty receiver and with an empty argument.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testComplementEmptyOperands() {
        IntegerSet empty = new IntegerSet();
        IntegerSet numbers = set(5, 7);
        assertEquals("[5, 7]", empty.complement(numbers).toString());
        assertEquals("[]", numbers.complement(empty).toString());
        assertEquals("[]", numbers.complement(numbers).toString());
        assertEquals("[5, 7]", numbers.toString());
        assertTrue(empty.isEmpty());
    }
 
    /**
     * Modify the complement result and verify neither input changes.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testComplementIndependentResult() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 3);
        IntegerSet result = first.complement(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[3]", result.toString());
        result.remove(3);
        result.add(99);
        assertEquals("[99]", result.toString());
        assertEquals("[1, 2]", first.toString());
        assertEquals("[2, 3]", second.toString());
    }
 
    // ===== isSubsetOf() =====
 
    /**
     * Verify a proper subset is recognized.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsSubsetOfProperSubset() {
        IntegerSet small = set(1, 2);
        IntegerSet large = set(1, 2, 3);
        assertTrue(small.isSubsetOf(large));
        assertFalse(large.isSubsetOf(small));
    }
 
    /**
     * Verify a set with an element missing from the other set is not a subset.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsSubsetOfNotSubset() {
        IntegerSet first = set(1, 4);
        IntegerSet second = set(1, 2, 3);
        assertFalse(first.isSubsetOf(second));
    }
 
    /**
     * Verify equal sets are subsets of each other.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsSubsetOfEqualSets() {
        IntegerSet first = set(2, 1);
        IntegerSet second = set(1, 2);
        assertTrue(first.isSubsetOf(second));
        assertTrue(second.isSubsetOf(first));
        assertTrue(first.isSubsetOf(first));
    }
 
    /**
     * Verify the empty set is a subset of a nonempty set, but not vice versa.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsSubsetOfEmptyCases() {
        IntegerSet empty = new IntegerSet();
        IntegerSet numbers = set(1);
        assertTrue(empty.isSubsetOf(numbers));
        assertFalse(numbers.isSubsetOf(empty));
        assertTrue(empty.isSubsetOf(empty));
    }
 
    // ===== isDisjoint() =====
 
    /**
     * Verify disjoint sets return true.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsDisjointNoOverlap() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(3, 4);
        assertTrue(first.isDisjoint(second));
        assertTrue(second.isDisjoint(first));
    }
 
    /**
     * Verify overlapping sets return false.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsDisjointOverlap() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 4);
        assertFalse(first.isDisjoint(second));
        assertFalse(second.isDisjoint(first));
    }
 
    /**
     * Verify disjointness with an empty set and with the same nonempty object.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsDisjointEmptyAndSameOperand() {
        IntegerSet empty = new IntegerSet();
        IntegerSet numbers = set(1);
        assertTrue(empty.isDisjoint(numbers));
        assertTrue(numbers.isDisjoint(empty));
        assertTrue(empty.isDisjoint(empty));
        assertFalse(numbers.isDisjoint(numbers));
    }
 
    // ===== symmetricDiff() =====
 
    /**
     * Verify symmetric difference contains elements appearing in exactly one set.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testSymmetricDiffPartiallyOverlappingSets() {
        IntegerSet first = set(-3, 0, 8, 15);
        IntegerSet second = set(-3, 8, 11, 22);
        IntegerSet result = first.symmetricDiff(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[0, 11, 15, 22]", result.toString());
        assertEquals(4, result.length());
        assertEquals("[-3, 0, 8, 15]", first.toString());
        assertEquals("[-3, 8, 11, 22]", second.toString());
    }
 
    /**
     * Verify symmetric difference of identical sets is empty.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSymmetricDiffIdenticalSets() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 1);
        IntegerSet distinctInputResult = first.symmetricDiff(second);
        IntegerSet sameInputResult = first.symmetricDiff(first);
        assertEquals("[]", distinctInputResult.toString());
        assertEquals("[]", sameInputResult.toString());
        assertNotSame(first, sameInputResult);
        assertEquals("[1, 2]", first.toString());
        assertEquals("[1, 2]", second.toString());
    }
 
    /**
     * Verify behavior with an empty set and with disjoint sets.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSymmetricDiffEmptyAndDisjointSets() {
        IntegerSet empty = new IntegerSet();
        IntegerSet first = set(1);
        IntegerSet second = set(2, 3);
        assertEquals("[2, 3]", empty.symmetricDiff(second).toString());
        assertEquals("[2, 3]", second.symmetricDiff(empty).toString());
        assertEquals("[1, 2, 3]", first.symmetricDiff(second).toString());
        assertEquals("[]", empty.symmetricDiff(empty).toString());
    }
 
    /**
     * Modify the result and verify both input sets remain unchanged.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSymmetricDiffIndependentResult() {
        IntegerSet first = set(1, 2);
        IntegerSet second = set(2, 3);
        IntegerSet result = first.symmetricDiff(second);
        assertNotSame(first, result);
        assertNotSame(second, result);
        assertEquals("[1, 3]", result.toString());
        result.remove(1);
        result.add(99);
        assertEquals("[3, 99]", result.toString());
        assertEquals("[1, 2]", first.toString());
        assertEquals("[2, 3]", second.toString());
    }
 
    // ===== isEmpty() =====
 
    /**
     * Verify a newly constructed set is empty.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsEmptyNewSet() {
        IntegerSet numbers = new IntegerSet();
        assertTrue(numbers.isEmpty());
    }
 
    /**
     * Verify a set with an element is not empty.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsEmptyPopulatedSet() {
        IntegerSet numbers = set(0);
        assertFalse(numbers.isEmpty());
        assertEquals(1, numbers.length());
    }
 
    /**
     * Clear a populated set and verify it is empty.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsEmptyAfterClear() {
        IntegerSet numbers = set(1);
        assertFalse(numbers.isEmpty());
        numbers.clear();
        assertTrue(numbers.isEmpty());
        assertEquals(0, numbers.length());
    }
 
    // ===== toString() =====
 
    /**
     * Verify elements appear in ascending numeric order regardless of insertion order.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testToStringAscendingOrder() {
        IntegerSet numbers = set(8, -3, 15, 0, -12);
        assertEquals("[-12, -3, 0, 8, 15]", numbers.toString());
    }
 
    /**
     * Verify an empty set formats as [].
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testToStringEmptyFormatting() {
        IntegerSet numbers = new IntegerSet();
        assertEquals("[]", numbers.toString());
    }
 
    /**
     * Verify comma-space formatting, brackets, and duplicate suppression.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testToStringExactSpacingAndDuplicates() {
        IntegerSet numbers = set(2, 1, 2, 3);
        assertEquals("[1, 2, 3]", numbers.toString());
        assertEquals(3, numbers.length());
        assertEquals("[7]", set(7).toString());
    }
 

    /** Creates a fresh test fixture containing the supplied integers. */
    private static IntegerSet set(int... values) {
        IntegerSet result = new IntegerSet();
        for (int value : values) {
            result.add(value);
        }
        return result;
    }

}