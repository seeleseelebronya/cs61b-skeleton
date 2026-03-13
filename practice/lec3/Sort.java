/** Selection sort String[] */
public class Sort {
    public static void sort(String[] input) {
        sort(input, 0);
    }

    private static void sort(String[] input, int startIndex) {
        // Basic case
        if (startIndex >= input.length) {
            return;
        }

        // Find the smallest one and swap
        swap(input, startIndex, smallestIndex(input, startIndex));

        // Sort next (recursion)
        sort(input, startIndex + 1);
    }

    public static int smallestIndex(String[] input, int startIndex) {
        int smallerIndex = startIndex;
        for (int i = startIndex; i < input.length; i += 1) {
            if (input[i].compareToIgnoreCase(input[smallerIndex]) < 0) {
                smallerIndex = i;
            }
        }
        return smallerIndex;
    }

    public static void swap(String[] input, int index1, int index2) {
        String temp = input[index1];
        input[index1] = input[index2];
        input[index2] = temp;
    }
}
