import java.util.Scanner;

public class SearchingSortingProject {
    private static final int[] SEARCH_VALUES = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};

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
                    case "4":
                    case "5":
                        System.out.println();
                        System.out.println("Choice " + choice + " not implemented.");
                        System.out.println();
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
}
