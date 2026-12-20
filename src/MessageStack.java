public class MessageStack {
    private class Node {
        Message data;
        Node next;

        Node(Message data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node top;
    private int count;

    public MessageStack() {
        this.top = null;
        this.count = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int length() {
        return count;
    }

    public void push(Message msg) {
        Node newNode = new Node(msg);
        newNode.next = top;
        top = newNode;
        count++;
    }

    public Message pop() {
        if (isEmpty()) {
            return null;
        }
        Message temp = top.data;
        top = top.next;
        count--;
        return temp;
    }

    public Message top() {
        if (isEmpty()) {
            return null;
        }
        return top.data;
    }

    public void displayLatestToOldest() {
        if (isEmpty()) {
            System.out.println("No sent messages.");
            return;
        }
        Node current = top;
        while (current != null) {
            System.out.println("Msg ID: " + current.data.getId()
                    + " | To User ID: " + current.data.getReceiverId()
                    + " | Text: " + current.data.getContent());
            current = current.next;
        }
    }

    public String getLatestToOldestText() {
        if (isEmpty()) {
            return "No sent messages.";
        }
        String result = "";
        Node current = top;
        while (current != null) {
            result += "Msg ID: " + current.data.getId()
                    + " | To User ID: " + current.data.getReceiverId()
                    + " | Text: " + current.data.getContent() + "\n";
            current = current.next;
        }
        return result;
    }
    public Message[] toArray() {
        int count = 0;
        Node current = top;

        while (current != null) {
            count++;
            current = current.next;
        }

        Message[] arr = new Message[count];
        current = top;
        int index = 0;

        while (current != null) {
            arr[index] = current.data;
            index++;
            current = current.next;
        }

        return arr;
    }
}
