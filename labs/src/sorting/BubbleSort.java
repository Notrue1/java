package sorting;

import java.util.Arrays;

public class BubbleSort {
    public static void sort(int[] items) {
        // После каждого прохода наибольший из оставшихся элементов уже на месте.
        for (int end = items.length - 1; end > 0; end--) {
            boolean swapped = false;
            for (int i = 1; i <= end; i++) {
                if (items[i - 1] > items[i]) {
                    int previous = items[i - 1];
                    items[i - 1] = items[i];
                    items[i] = previous;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    public static void main(String[] args) {
        int[] items = {5, -1, 3, 5, 0};
        System.out.println("До сортировки: " + Arrays.toString(items));
        sort(items);
        System.out.println("После сортировки: " + Arrays.toString(items));
    }
}
