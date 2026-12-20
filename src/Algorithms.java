public class Algorithms {

    public static void insertionSortById(Contact[] arr) {
        for (int i = 1; i < arr.length; i++) {
            Contact key = arr[i];
            int j = i - 1;

            while (j >= 0 && arr[j].getContactId() > key.getContactId()) {
                arr[j + 1] = arr[j];
                j--;
            }

            arr[j + 1] = key;
        }
    }

    public static void insertionSortByMessagesDesc(Contact[] arr) {
        for (int i = 1; i < arr.length; i++) {
            Contact key = arr[i];
            int j = i - 1;

            while (j >= 0 && arr[j].getMessagesCount() < key.getMessagesCount()) {
                arr[j + 1] = arr[j];
                j--;
            }

            arr[j + 1] = key;
        }
    }

    public static Contact binarySearchById(Contact[] arr, int targetId) {
        insertionSortById(arr);

        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = (low + high) / 2;

            if (arr[mid].getContactId() == targetId) {
                return arr[mid];
            } else if (arr[mid].getContactId() < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return null;
    }
}
