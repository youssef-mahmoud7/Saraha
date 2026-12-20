import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class FileManager {

    static final String USERS = "users.txt";
    static final String MESSAGES = "messages.txt";
    static final String CONTACTS = "contacts.txt";
    static final String FAVORITES = "favorites.txt";

    public static void saveUsers(UserList users) {
        try (PrintWriter out = new PrintWriter(USERS)) {
            for (User u : users.toArray()) {
                out.println(u.getId() + "|" + u.getUsername() + "|" + u.getPassword());
            }
        } catch (Exception e) {
            System.out.println("Error saving users.");
        }
    }

    public static int loadUsers(UserList users) {
        int maxId = 0;

        try (Scanner in = new Scanner(new File(USERS))) {
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split("\\|", 3);

                if (d.length != 3) continue;

                int id = Integer.parseInt(d[0]);

                if (users.findById(id) == null) {
                    users.append(new User(id, d[1], d[2]));
                }

                if (id > maxId) maxId = id;
            }
        } catch (Exception e) {
        }

        return maxId;
    }

    public static void saveMessages(UserList users) {
        try (PrintWriter out = new PrintWriter(MESSAGES)) {
            for (User u : users.toArray()) {
                Message[] arr = u.getSentMessages().toArray();

                for (int i = arr.length - 1; i >= 0; i--) {
                    Message m = arr[i];
                    out.println(m.getId() + "|" + m.getSenderId() + "|"
                            + m.getReceiverId() + "|" + m.getContent());
                }
            }
        } catch (Exception e) {
            System.out.println("Error saving messages.");
        }
    }

    public static int loadMessages(UserList users) {
        int maxId = 99;

        try (Scanner in = new Scanner(new File(MESSAGES))) {
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split("\\|", 4);

                if (d.length != 4) continue;

                int id = Integer.parseInt(d[0]);
                User sender = users.findById(Integer.parseInt(d[1]));
                User receiver = users.findById(Integer.parseInt(d[2]));

                if (sender == null || receiver == null) continue;

                Message m = new Message(id, sender.getId(),
                        receiver.getId(), d[3]);

                sender.getSentMessages().push(m);
                receiver.getReceivedMessages().append(m);

                if (id > maxId) maxId = id;
            }
        } catch (Exception e) {
        }

        return maxId;
    }

    public static void saveContacts(UserList users) {
        try (PrintWriter out = new PrintWriter(CONTACTS)) {
            for (User u : users.toArray()) {
                for (Contact c : u.getContacts().toArray()) {
                    out.println(u.getId() + "|" + c.getContactId()
                            + "|" + c.getMessagesCount());
                }
            }
        } catch (Exception e) {
            System.out.println("Error saving contacts.");
        }
    }

    public static void loadContacts(UserList users) {
        try (Scanner in = new Scanner(new File(CONTACTS))) {
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split("\\|");

                if (d.length != 3) continue;

                User u = users.findById(Integer.parseInt(d[0]));
                int contactId = Integer.parseInt(d[1]);
                int count = Integer.parseInt(d[2]);

                if (u != null && users.findById(contactId) != null
                        && u.getContacts().findContact(contactId) == null) {
                    u.getContacts().insertLast(new Contact(contactId, count));
                }
            }
        } catch (Exception e) {
        }
    }

    public static void saveFavorites(UserList users) {
        try (PrintWriter out = new PrintWriter(FAVORITES)) {
            for (User u : users.toArray()) {
                for (Message m : u.getFavoriteMessages().toArray()) {
                    out.println(u.getId() + "|" + m.getId());
                }
            }
        } catch (Exception e) {
            System.out.println("Error saving favorites.");
        }
    }

    public static void loadFavorites(UserList users) {
        try (Scanner in = new Scanner(new File(FAVORITES))) {
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split("\\|");

                if (d.length != 2) continue;

                User u = users.findById(Integer.parseInt(d[0]));
                int msgId = Integer.parseInt(d[1]);

                if (u == null) continue;

                Message m = u.getReceivedMessages().findById(msgId);

                if (m != null && !u.getFavoriteMessages().contains(msgId)) {
                    u.getFavoriteMessages().enqueue(m);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    public static void saveAllData(UserList users) {
        saveUsers(users);
        saveMessages(users);
        saveContacts(users);
        saveFavorites(users);
    }

}
