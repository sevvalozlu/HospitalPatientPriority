package hospital.structures;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Custom merge sort")
class MergeSortTest {
    @Test
    @DisplayName("Empty and single-item lists are handled")
    void smallLists() {
        assertEquals(Collections.emptyList(), MergeSort.sorted(new ArrayList<Integer>(), Comparator.naturalOrder()));
        assertEquals(List.of(1), MergeSort.sorted(List.of(1), Comparator.naturalOrder()));
    }

    @Test
    @DisplayName("Items that compare as equal keep their order (stability)")
    void stable() {
        List<String> input = Arrays.asList("bb", "a", "cc", "d", "aa");
        assertEquals(List.of("a", "d", "bb", "cc", "aa"),
                MergeSort.sorted(input, Comparator.comparingInt(String::length)));
        assertEquals(List.of("bb", "a", "cc", "d", "aa"), input, "the input must not change");
    }

    @Test
    @DisplayName("S7 50,000 random numbers are sorted like the JDK sorts them")
    void matchesJdkSort() {
        Random random = new Random(3);
        List<Integer> input = new ArrayList<>();
        for (int i = 0; i < 50_000; i++) {
            input.add(random.nextInt(10_000));
        }
        List<Integer> expected = new ArrayList<>(input);
        Collections.sort(expected);
        assertEquals(expected, MergeSort.sorted(input, Comparator.naturalOrder()));
    }
}
