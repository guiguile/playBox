import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.StringJoiner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public class SearchingSortingProject {
    private static final int[] SEARCH_VALUES = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
    private static final int SORT_SIZE = 10;
    private static final int BENCHMARK_STEP = 1_000;
    private static final int BENCHMARK_SIZES = 10;
    private static final int BENCHMARK_TRIALS = 3;

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();
                if (!scanner.hasNext()) {
                    return;
                }

                String choice = scanner.next();
                switch (choice) {
                    case "q":
                    case "Q":
                        return;
                    case "1":
                    case "2":
                        boolean useBinarySearch = choice.equals("2");
                        if (!runSearch(scanner, useBinarySearch)) {
                            return;
                        }
                        break;
                    case "3":
                        runSort("insertion sorting", SearchingSortingProject::insertionSort);
                        break;
                    case "4":
                        runSort("quicksort", SearchingSortingProject::quickSort);
                        break;
                    case "5":
                        runBenchmark();
                        break;
                    default:
                        System.out.println();
                        System.out.println("Invalid choice.");
                        System.out.println();
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("Menu of Searching and Sorting Testbed.");
        System.out.println();
        System.out.println("1)   Linear searching");
        System.out.println("2)   Binary searching");
        System.out.println("3)   n^2 type of sorting");
        System.out.println("4)   n * log(n) type of sorting");
        System.out.println("5)   Sorting performance");
        System.out.println();
        System.out.println("q/Q) Quit");
        System.out.println();
        System.out.print("Your choice:  ");
        System.out.flush();
    }

    private static boolean runSearch(Scanner scanner, boolean useBinarySearch) {
        String searchName = useBinarySearch ? "binary" : "linear";
        System.out.print("In the list are values 0, ..., 9; which value would you like to search with "
                + searchName + " search? ");
        System.out.flush();

        if (!scanner.hasNext()) {
            return false;
        }

        System.out.println();
        if (scanner.hasNextInt()) {
            int target = scanner.nextInt();
            boolean found = useBinarySearch
                    ? binarySearch(SEARCH_VALUES, target)
                    : linearSearch(SEARCH_VALUES, target);
            System.out.println(found ? "Found" : "Not found");
        } else {
            scanner.next();
            System.out.println("Please enter an integer.");
        }
        System.out.println();
        return true;
    }

    static boolean linearSearch(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    // Binary search requires values sorted in ascending order.
    static boolean binarySearch(int[] values, int target) {
        int left = 0;
        int right = values.length - 1;

        while (left <= right) {
            int middle = left + (right - left) / 2;
            if (values[middle] == target) {
                return true;
            }

            // The middle value has already been checked.
            if (values[middle] < target) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return false;
    }

    private static void runSort(String sortName, Consumer<SortValue[]> sort) {
        SortValue[] values = randomValues(SORT_SIZE, -99, 100);

        System.out.println();
        System.out.println("Data set before " + sortName + ":");
        printValues(values);
        sort.accept(values);
        System.out.println();
        System.out.println("Data set after " + sortName + ":");
        printValues(values);
        System.out.println();
    }

    private static SortValue[] randomValues(int size, int min, int maxExclusive) {
        SortValue[] values = new SortValue[size];
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < values.length; i++) {
            values[i] = new SortValue(random.nextInt(min, maxExclusive));
        }
        return values;
    }

    private static void printValues(SortValue[] values) {
        StringJoiner line = new StringJoiner(" ");
        for (SortValue value : values) {
            line.add(Long.toString(value.number));
        }
        System.out.println(line);
    }

    static void insertionSort(SortValue[] values) {
        for (int i = 1; i < values.length; i++) {
            SortValue current = values[i];
            int position = i;
            // Shift larger values from the sorted prefix to open a slot.
            while (position > 0 && values[position - 1].compareTo(current) > 0) {
                values[position] = values[position - 1];
                position--;
            }
            values[position] = current;
        }
    }

    static void quickSort(SortValue[] values) {
        quickSort(values, 0, values.length - 1);
    }

    private static void quickSort(SortValue[] values, int first, int last) {
        if (first >= last) {
            return;
        }

        int pivotIndex = ThreadLocalRandom.current().nextInt(first, last + 1);
        SortValue pivot = values[pivotIndex];
        int left = first;
        int right = last;

        // Move values across the pivot until the two scan indices cross.
        while (left <= right) {
            while (values[left].compareTo(pivot) < 0) {
                left++;
            }
            while (values[right].compareTo(pivot) > 0) {
                right--;
            }
            if (left <= right) {
                swap(values, left, right);
                left++;
                right--;
            }
        }

        quickSort(values, first, right);
        quickSort(values, left, last);
    }

    static void selectionSort(SortValue[] values) {
        for (int i = 0; i < values.length - 1; i++) {
            int minimum = i;
            for (int j = i + 1; j < values.length; j++) {
                if (values[j].compareTo(values[minimum]) < 0) {
                    minimum = j;
                }
            }
            swap(values, i, minimum);
        }
    }

    private static void swap(SortValue[] values, int first, int second) {
        SortValue temporary = values[first];
        values[first] = values[second];
        values[second] = temporary;
    }

    static void mergeSort(SortValue[] values) {
        mergeSort(values, new SortValue[values.length], 0, values.length);
    }

    // The range includes first and ends just before end.
    private static void mergeSort(SortValue[] values, SortValue[] buffer, int first, int end) {
        if (end - first < 2) {
            return;
        }
        int middle = first + (end - first) / 2;
        mergeSort(values, buffer, first, middle);
        mergeSort(values, buffer, middle, end);

        int left = first;
        int right = middle;
        int output = first;
        while (left < middle && right < end) {
            if (values[left].compareTo(values[right]) <= 0) {
                buffer[output++] = values[left++];
            } else {
                buffer[output++] = values[right++];
            }
        }
        while (left < middle) {
            buffer[output++] = values[left++];
        }
        while (right < end) {
            buffer[output++] = values[right++];
        }
        System.arraycopy(buffer, first, values, first, end - first);
    }

    private static void runBenchmark() {
        List<SortingAlgorithm> algorithms = List.of(
                new SortingAlgorithm("insertionSort", SearchingSortingProject::insertionSort),
                new SortingAlgorithm("mergeSort", SearchingSortingProject::mergeSort),
                new SortingAlgorithm("quickSort", SearchingSortingProject::quickSort),
                new SortingAlgorithm("selectionSort", SearchingSortingProject::selectionSort)
        );
        int[] sizes = new int[BENCHMARK_SIZES];
        long[][] comparisons = new long[algorithms.size()][BENCHMARK_SIZES];
        long[][] elapsedNanos = new long[algorithms.size()][BENCHMARK_SIZES];

        SortValue[] warmup = randomValues(BENCHMARK_STEP, -1_000_000, 1_000_001);
        for (SortingAlgorithm algorithm : algorithms) {
            for (int trial = 0; trial < BENCHMARK_TRIALS; trial++) {
                algorithm.sort().accept(warmup.clone());
            }
        }

        for (int column = 0; column < sizes.length; column++) {
            sizes[column] = (column + 1) * BENCHMARK_STEP;
            SortValue[] input = randomValues(sizes[column], -1_000_000, 1_000_001);
            for (int row = 0; row < algorithms.size(); row++) {
                long[] trialCounts = new long[BENCHMARK_TRIALS];
                long[] trialTimes = new long[BENCHMARK_TRIALS];
                for (int trial = 0; trial < BENCHMARK_TRIALS; trial++) {
                    // Copy the same unsorted order before starting the timer.
                    SortValue[] working = input.clone();
                    SortValue.comparisons = 0;
                    long start = System.nanoTime();
                    algorithms.get(row).sort().accept(working);
                    trialTimes[trial] = System.nanoTime() - start;
                    trialCounts[trial] = SortValue.comparisons;
                }
                comparisons[row][column] = median(trialCounts);
                elapsedNanos[row][column] = median(trialTimes);
            }
        }

        System.out.printf("%-34s", "");
        for (int size : sizes) {
            System.out.printf("%12d", size);
        }
        System.out.println();
        for (int row = 0; row < algorithms.size(); row++) {
            String name = algorithms.get(row).name();
            System.out.printf("%-34s", name + ",random,comparisons");
            for (long count : comparisons[row]) {
                System.out.printf("%12d", count);
            }
            System.out.printf("%n%-34s", name + ",random,ms");
            for (long nanos : elapsedNanos[row]) {
                System.out.printf(Locale.ROOT, "%12.3f", nanos / 1_000_000.0);
            }
            System.out.println();
        }
        System.out.println();
    }

    private static long median(long[] values) {
        Arrays.sort(values);
        return values[values.length / 2];
    }

    private record SortingAlgorithm(String name, Consumer<SortValue[]> sort) {}

    static final class SortValue implements Comparable<SortValue> {
        private final long number;
        private static long comparisons;

        SortValue(long number) {
            this.number = number;
        }

        @Override
        public int compareTo(SortValue other) {
            comparisons++;
            return Long.compare(number, other.number);
        }
    }
}
