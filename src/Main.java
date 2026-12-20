
import java.util.Scanner;

public class Main {

    private static UserList allUsers = new UserList();
    private static int nextUserId = 1;
    private static int nextMessageId = 100;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        nextUserId = FileManager.loadUsers(allUsers) + 1;
        nextMessageId = FileManager.loadMessages(allUsers) + 1;

        FileManager.loadContacts(allUsers);
        FileManager.loadFavorites(allUsers);

        boolean running = true;

        while (running) {
            System.out.println("\n========================================");
            System.out.println("              S A R A H A               ");
            System.out.println("========================================");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            int choice = readInt(input);

            switch (choice) {
                case 1:
                    handleRegister(input);
                    break;

                case 2:
                    User loggedInUser = handleLogin(input);
                    if (loggedInUser != null) {
                        userDashboard(input, loggedInUser);
                    }
                    break;

                case 3:
                    FileManager.saveUsers(allUsers);
                    FileManager.saveMessages(allUsers);
                    FileManager.saveContacts(allUsers);
                    FileManager.saveFavorites(allUsers);

                    running = false;
                    System.out.println("bye bye!");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static int readInt(Scanner input) {
        return readInt(input, "Choose an option: ");
    }

    private static int readInt(Scanner input, String message) {
        while (true) {
            System.out.print(message);

            if (input.hasNextInt()) {
                int value = input.nextInt();
                input.nextLine();
                return value;
            }

            System.out.println("Invalid input! Please enter a number.");
            input.nextLine();
        }
    }

    private static boolean confirm(Scanner input, String message) {
        while (true) {
            System.out.print("\n" + message + " (Y/N): ");

            String answer = input.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("[WARNING] Please enter [Y or N]");
        }
    }

    private static void handleRegister(Scanner input) {
        System.out.print("Enter new username: ");
        String username = input.next();
        input.nextLine();

        if (allUsers.findByUsername(username) != null) {
            System.out.println("Username already exists!");
            return;
        }

        System.out.print("Enter password: ");
        String password = input.next();
        input.nextLine();

        User newUser = new User(nextUserId++, username, password);
        allUsers.append(newUser);

        System.out.println("Registered successfully! Your User ID is: " + newUser.getId());
    }

    private static User handleLogin(Scanner input) {
        System.out.print("Enter username: ");
        String username = input.next();
        input.nextLine();

        System.out.print("Enter password: ");
        String password = input.next();
        input.nextLine();

        User user = allUsers.login(username, password);

        if (user == null) {
            System.out.println("Invalid username or password.");
        } else {
            System.out.println("Welcome " + user.getUsername()
                    + "! (Your ID: " + user.getId() + ")");
        }

        return user;
    }

    private static void sendMessageHelper(User sender, User receiver, String content) {
        Message msg = new Message(
                nextMessageId++,
                sender.getId(),
                receiver.getId(),
                content
        );

        sender.getSentMessages().push(msg);
        receiver.getReceivedMessages().append(msg);

        Contact cInSender = sender.getContacts().findContact(receiver.getId());
        if (cInSender != null) {
            cInSender.incrementMessages();
        }

        Contact cInReceiver = receiver.getContacts().findContact(sender.getId());
        if (cInReceiver != null) {
            cInReceiver.incrementMessages();
        }
    }

    private static void userDashboard(Scanner input, User currentUser) {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("              S A R A H A               ");
            System.out.println("========================================");
            System.out.println("\n            Main Menu                 ");
            System.out.println("\n Welcome, " + currentUser.getUsername() + "!");
            System.out.println("1. Contacts");
            System.out.println("2. Messages");
            System.out.println("3. Favorites");
            System.out.println("4. My Profile");
            System.out.println("5. Logout");

            int choice = readInt(input);

            switch (choice) {
                case 1:
                    contactsMenu(input, currentUser);
                    break;

                case 2:
                    messagesMenu(input, currentUser);
                    break;

                case 3:
                    favoritesMenu(input, currentUser);
                    break;

                case 4:
                    viewMyProfile(currentUser);
                    break;

                case 5:
                    System.out.println("[SUCCESS] Logged out successfully.");
                    return;

                default:
                    System.out.println("[ERROR] Invalid option.");
            }
        }
    }

    private static void contactsMenu(Scanner input, User currentUser) {
        while (true) {
            System.out.println("\n=========== CONTACTS ===========");
            System.out.println("1. Add Contact");
            System.out.println("2. Remove Contact");
            System.out.println("3. Search Contact");
            System.out.println("4. View All Contacts (Sorted)");
            System.out.println("5. Back to Main Menu");

            int choice = readInt(input);

            switch (choice) {
                case 1:
                    addContact(input, currentUser);
                    break;

                case 2:
                    removeContact(input, currentUser);
                    break;

                case 3:
                    searchContact(input, currentUser);
                    break;

                case 4:
                    viewSortedContacts(currentUser);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("[ERROR] Invalid option.");
            }
        }
    }

    private static void messagesMenu(Scanner input, User currentUser) {
        while (true) {
            System.out.println("\n=========== MESSAGES ===========");
            System.out.println("1. Send Message");
            System.out.println("2. Undo Last Sent Message");
            System.out.println("3. View Sent Messages");
            System.out.println("4. View Received Messages");
            System.out.println("5. Back to Main Menu");

            int choice = readInt(input);

            switch (choice) {
                case 1:
                    sendMessage(input, currentUser);
                    break;

                case 2:
                    undoLastSentMessage(input, currentUser);
                    break;

                case 3:
                    currentUser.getSentMessages().displayLatestToOldest();
                    break;

                case 4:
                    viewReceivedFromContact(input, currentUser);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("[ERROR] Invalid option.");
            }
        }
    }

    private static void favoritesMenu(Scanner input, User currentUser) {
        while (true) {
            System.out.println("\n=========== FAVORITES ===========");
            System.out.println("1. Add Message to Favorites");
            System.out.println("2. Remove Oldest Favorite");
            System.out.println("3. View All Favorite Messages");
            System.out.println("4. Back to Main Menu");

            int choice = readInt(input);

            switch (choice) {
                case 1:
                    addToFavorites(input, currentUser);
                    break;

                case 2:
                    removeOldestFavorite(input, currentUser);
                    break;

                case 3:
                    currentUser.getFavoriteMessages().displayAll();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("[ERROR] Invalid option.");
            }
        }
    }

    private static void viewMyProfile(User currentUser) {
        int contactsCount = currentUser.getContacts().toArray().length;
        int sentMessagesCount = currentUser.getSentMessages().length();
        int receivedMessagesCount = currentUser.getReceivedMessages().length();
        int favoriteMessagesCount = currentUser.getFavoriteMessages().length();

        System.out.println("\n========================================");
        System.out.println("               MY PROFILE               ");
        System.out.println("========================================");

        System.out.println("\nUsername          : " + currentUser.getUsername());
        System.out.println("User ID           : " + currentUser.getId());

        System.out.println("\n---------- ACCOUNT STATISTICS ----------");

        System.out.println("Contacts          : " + contactsCount);
        System.out.println("Sent Messages     : " + sentMessagesCount);
        System.out.println("Received Messages : " + receivedMessagesCount);
        System.out.println("Favorite Messages : " + favoriteMessagesCount);

    }

    private static void addContact(Scanner input, User currentUser) {
        int targetId = readInt(input, "Enter User ID to add to contacts: ");

        if (targetId == currentUser.getId()) {
            System.out.println("You cannot add yourself.");
            return;
        }

        User targetUser = allUsers.findById(targetId);

        if (targetUser == null) {
            System.out.println("User ID does not exist.");
            return;
        }

        if (currentUser.getContacts().findContact(targetId) != null) {
            System.out.println("This user is already in your contacts.");
            return;
        }

        if (!currentUser.getReceivedMessages().hasMessageFrom(targetId)) {
            System.out.println("Cannot add! This user has never sent you a message.");
            return;
        }

        int totalBetween =
                currentUser.getReceivedMessages().countMessagesFrom(targetId)
                        + targetUser.getReceivedMessages().countMessagesFrom(currentUser.getId());

        Contact newContact = new Contact(targetId, totalBetween);
        currentUser.getContacts().insertLast(newContact);

        System.out.println("Contact (ID: " + targetId
                + ") added successfully! Messages between you: " + totalBetween);
    }

    private static void removeContact(Scanner input, User currentUser) {
        int targetId = readInt(input, "Enter Contact ID to remove: ");

        if (currentUser.getContacts().findContact(targetId) == null) {
            System.out.println("[ERROR] Contact not found in your list.");
            return;
        }

        if (confirm(input, "Are you sure you want to remove this contact?")) {
            boolean removed = currentUser.getContacts().deleteById(targetId);

            if (removed) {
                System.out.println("[SUCCESS] Contact removed. You can still view messages between you.");
            } else {
                System.out.println("[ERROR] Contact not found in your list.");
            }
        } else {
            System.out.println("[WARNING] Operation cancelled.");
        }
    }

    private static void sendMessage(Scanner input, User currentUser) {
        int receiverId = readInt(input, "Enter Receiver User ID: ");

        if (receiverId == currentUser.getId()) {
            System.out.println("You cannot send a message to yourself.");
            return;
        }

        User receiver = allUsers.findById(receiverId);

        if (receiver == null) {
            System.out.println("Receiver ID not found.");
            return;
        }

        System.out.print("Enter message content: ");
        String content = input.nextLine();

        sendMessageHelper(currentUser, receiver, content);

        System.out.println("Your message has been sent Anonymously");
    }

    private static void undoLastSentMessage(Scanner input, User currentUser) {
        if (currentUser.getSentMessages().isEmpty()) {
            System.out.println("[WARNING] No sent messages to undo.");
            return;
        }

        if (confirm(input, "Are you sure you want to undo the last sent message?")) {
            Message undone = currentUser.getSentMessages().pop();

            User receiver = allUsers.findById(undone.getReceiverId());

            if (receiver != null) {
                receiver.getReceivedMessages().deleteById(undone.getId());
                receiver.getFavoriteMessages().removeById(undone.getId());

                Contact cInSender = currentUser.getContacts().findContact(receiver.getId());
                if (cInSender != null) {
                    cInSender.decrementMessages();
                }

                Contact cInReceiver = receiver.getContacts().findContact(currentUser.getId());
                if (cInReceiver != null) {
                    cInReceiver.decrementMessages();
                }
            }

            System.out.println("[SUCCESS] Undone last sent message: \""
                    + undone.getContent() + "\"");
        } else {
            System.out.println("[WARNING] Operation cancelled.");
        }
    }

    private static void searchContact(Scanner input, User currentUser) {
        int targetId = readInt(input, "Enter Contact ID to search: ");

        Contact[] arr = currentUser.getContacts().toArray();
        Contact found = Algorithms.binarySearchById(arr, targetId);

        if (found == null) {
            System.out.println("NOT FOUND");
        } else {
            System.out.println("Found -> Contact ID: " + found.getContactId()
                    + " | Messages Between You: " + found.getMessagesCount());
        }
    }

    private static void viewSortedContacts(User currentUser) {
        Contact[] arr = currentUser.getContacts().toArray();

        if (arr.length == 0) {
            System.out.println("Your contacts list is empty.");
            return;
        }

        Algorithms.insertionSortByMessagesDesc(arr);

        System.out.println("Contacts sorted by number of messages:");

        for (int i = 0; i < arr.length; i++) {
            System.out.println((i + 1) + ". Contact ID: " + arr[i].getContactId()
                    + " | Messages: " + arr[i].getMessagesCount());
        }
    }

    private static void viewReceivedFromContact(Scanner input, User currentUser) {
        int senderId = readInt(input, "Enter Contact/Sender ID: ");
        currentUser.getReceivedMessages().displayFromSender(senderId);
    }

    private static void addToFavorites(Scanner input, User currentUser) {
        System.out.println("Your received messages:");
        currentUser.getReceivedMessages().displayAll();

        int msgId = readInt(input, "Enter Message ID to add to favorites: ");

        Message msg = currentUser.getReceivedMessages().findById(msgId);

        if (msg == null) {
            System.out.println("Message ID not found in your received messages.");
            return;
        }

        if (currentUser.getFavoriteMessages().contains(msgId)) {
            System.out.println("Message is already in favorites.");
            return;
        }

        currentUser.getFavoriteMessages().enqueue(msg);

        System.out.println("Message added to favorites!");
    }

    private static void removeOldestFavorite(Scanner input, User currentUser) {
        if (currentUser.getFavoriteMessages().isEmpty()) {
            System.out.println("[WARNING] Favorites list is empty.");
            return;
        }

        if (confirm(input, "Are you sure you want to remove the oldest favorite message?")) {
            Message removed = currentUser.getFavoriteMessages().dequeue();

            System.out.println("[SUCCESS] Removed oldest favorite message: \""
                    + removed.getContent() + "\"");
        } else {
            System.out.println("[WARNING] Operation cancelled.");
        }
    }
}
