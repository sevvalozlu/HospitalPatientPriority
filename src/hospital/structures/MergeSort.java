package hospital.structures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Top-down merge sort written from scratch. It is stable and always takes O(N log N) time,
 * at the cost of O(N) extra memory.
 */
public final class MergeSort {
    private MergeSort() {
    }

    /** Returns a new sorted list and leaves the input unchanged. */
    public static <T> List<T> sorted(List<T> input, Comparator<? super T> comparator) {
        List<T> result = new ArrayList<>(input);
        List<T> buffer = new ArrayList<>(input);
        sort(result, buffer, 0, result.size() - 1, comparator);
        return result;
    }

    private static <T> void sort(List<T> a, List<T> buffer, int low, int high, Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int middle = low + (high - low) / 2;
        sort(a, buffer, low, middle, comparator);
        sort(a, buffer, middle + 1, high, comparator);
        merge(a, buffer, low, middle, high, comparator);
    }

    private static <T> void merge(List<T> a, List<T> buffer, int low, int middle, int high,
                                  Comparator<? super T> comparator) {
        for (int k = low; k <= high; k++) {
            buffer.set(k, a.get(k));
        }
        int left = low;
        int right = middle + 1;
        for (int k = low; k <= high; k++) {
            // Take the right item only when it is strictly smaller. This keeps the sort stable.
            boolean takeRight = left > middle
                    || (right <= high && comparator.compare(buffer.get(right), buffer.get(left)) < 0);
            a.set(k, takeRight ? buffer.get(right++) : buffer.get(left++));
        }
    }
}
