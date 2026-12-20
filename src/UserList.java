public class UserList {
    private class Node {
        User data;
        Node next;

        Node(User data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;

    public UserList() {
        this.head = null;
    }

    public void append(User user) {
        Node newNode = new Node(user);
        if (head == null) {
            head = newNode;
            return;
        }
        Node current = head;
        while (current.next != null) {
            current = current.next;
        }
        current.next = newNode;
    }

    public User findByUsername(String username) {
        Node current = head;
        while (current != null) {
            if (current.data.getUsername().equals(username)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    public User findById(int id) {
        Node current = head;
        while (current != null) {
            if (current.data.getId() == id) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    public User login(String username, String password) {
        Node current = head;
        while (current != null) {
            if (current.data.getUsername().equals(username)
                    && current.data.getPassword().equals(password)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    public User[] toArray() {
        int count = 0;
        Node current = head;

        while (current != null) {
            count++;
            current = current.next;
        }

        User[] arr = new User[count];
        current = head;
        int index = 0;

        while (current != null) {
            arr[index] = current.data;
            index++;
            current = current.next;
        }

        return arr;
    }

}