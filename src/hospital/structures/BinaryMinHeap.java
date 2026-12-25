package hospital.structures;

import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Binary min heap written from scratch, without java.util.PriorityQueue or algs4.
 *
 * <p>The items form a complete binary tree stored in an array from index 1, so the children of
 * node k are 2k and 2k + 1. Every parent is less than or equal to its children, which keeps the
 * smallest item at index 1. Insert and removal follow one root-to-leaf path: O(log N).
 *
 * <p>The simulator uses it to find the doctor who becomes free first, and the benchmark compares
 * it with Princeton's MinPQ.
 */
public class BinaryMinHeap<T> {
    private static final int INITIAL_CAPACITY = 16;

    private final Comparator<? super T> comparator;
    private T[] items = newArray(INITIAL_CAPACITY + 1);
    private int size;

    public BinaryMinHeap(Comparator<? super T> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("A comparator is required.");
        }
        this.comparator = comparator;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** Adds an item in O(log N) amortised time. */
    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Null items are not allowed.");
        }
        if (size == items.length - 1) {
            resize(items.length * 2);
        }
        items[++size] = item;
        swim(size);
    }

    /** Returns the smallest item without removing it, in O(1) time. */
    public T peekMin() {
        requireNotEmpty();
        return items[1];
    }

    /** Removes and returns the smallest item in O(log N) amortised time. */
    public T removeMin() {
        requireNotEmpty();
        T min = items[1];
        items[1] = items[size];
        items[size--] = null; // Clear the slot so the removed object can be garbage collected.
        sink(1);
        if (size > INITIAL_CAPACITY && size == (items.length - 1) / 4) {
            resize(items.length / 2);
        }
        return min;
    }

    /** Moves an item up while it is smaller than its parent. */
    private void swim(int k) {
        T item = items[k];
        while (k > 1 && comparator.compare(item, items[k / 2]) < 0) {
            items[k] = items[k / 2];
            k /= 2;
        }
        items[k] = item;
    }

    /** Moves an item down while it is larger than its smaller child. */
    private void sink(int k) {
        T item = items[k];
        while (2 * k <= size) {
            int child = 2 * k;
            if (child < size && comparator.compare(items[child + 1], items[child]) < 0) {
                child++;
            }
            if (comparator.compare(item, items[child]) <= 0) {
                break;
            }
            items[k] = items[child];
            k = child;
        }
        items[k] = item;
    }

    private void resize(int capacity) {
        T[] copy = newArray(capacity);
        System.arraycopy(items, 1, copy, 1, size);
        items = copy;
    }

    private void requireNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("The heap is empty.");
        }
    }

    @SuppressWarnings("unchecked") // Safe: the array is private and only ever holds T.
    private static <T> T[] newArray(int length) {
        return (T[]) new Object[length];
    }
}
