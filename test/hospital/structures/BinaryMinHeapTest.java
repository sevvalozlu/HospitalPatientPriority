package hospital.structures;

import edu.princeton.cs.algs4.MinPQ;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Custom binary min heap")
class BinaryMinHeapTest {
    private final BinaryMinHeap<Integer> heap = new BinaryMinHeap<>(Comparator.naturalOrder());

    @Test
    @DisplayName("S5 An empty heap reports that it is empty")
    void emptyHeap() {
        assertTrue(heap.isEmpty());
        assertThrows(NoSuchElementException.class, heap::removeMin);
        assertThrows(NoSuchElementException.class, heap::peekMin);
        assertThrows(IllegalArgumentException.class, () -> heap.insert(null));
    }

    @Test
    @DisplayName("Peek does not remove; duplicates are kept")
    void peekAndDuplicates() {
        heap.insert(4);
        heap.insert(2);
        heap.insert(2);
        assertEquals(2, heap.peekMin());
        assertEquals(3, heap.size());
        assertEquals(2, heap.removeMin());
        assertEquals(2, heap.removeMin());
        assertEquals(4, heap.removeMin());
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("S7 100,000 random inserts and removals match Princeton's MinPQ exactly")
    void matchesPrincetonMinPQ() {
        MinPQ<Integer> expected = new MinPQ<>();
        Random random = new Random(1);
        for (int i = 0; i < 100_000; i++) {
            if (expected.isEmpty() || random.nextInt(3) > 0) {
                int value = random.nextInt(1000);
                heap.insert(value);
                expected.insert(value);
            } else {
                assertEquals(expected.delMin(), heap.removeMin());
            }
            assertEquals(expected.size(), heap.size());
        }
        while (!expected.isEmpty()) {
            assertEquals(expected.delMin(), heap.removeMin());
        }
        assertTrue(heap.isEmpty());
    }
}
