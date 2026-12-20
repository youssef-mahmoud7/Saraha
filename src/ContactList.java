
import java.util.ArrayList;

public class ContactList {

    private ArrayList<Contact> contacts;

    public ContactList() {
        contacts = new ArrayList<>();
    }

    public void insertLast(Contact contact) {
        contacts.add(contact);
    }

    public boolean deleteById(int contactId) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getContactId() == contactId) {
                contacts.remove(i);
                return true;
            }
        }
        return false;
    }

    public Contact findContact(int contactId) {
        for (Contact contact : contacts) {
            if (contact.getContactId() == contactId) {
                return contact;
            }
        }
        return null;
    }

    public Contact[] toArray() {
        return contacts.toArray(new Contact[0]);
    }
}
