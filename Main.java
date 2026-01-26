import java.io.*;
import java.util.*;

/*
 * Contact Book Application
 * Demonstrates OOP concepts, file handling, security, and error handling
 * Author: Nahom
 */

// ===================== Encapsulation =====================
class Contact {
    private String name;
    private String phone;
    private String email;

    public Contact(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
}

// ===================== Abstraction =====================
abstract class ContactOperations {
    abstract void addContact();
    abstract void displayContacts();
    abstract void searchContact();
    abstract void updateContact();
    abstract void deleteContact();
}

// ===================== Inheritance + File Handling =====================
class ContactBook extends ContactOperations {

    private List<Contact> contacts = new ArrayList<>();
    private final String FILE_NAME = "contacts.txt";
    private Scanner scanner;

    public ContactBook(Scanner scanner) {
        this.scanner = scanner;
        loadFromFile();
    }

    private void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            while (true) {
                String name = br.readLine();
                if (name == null) break;
                String phone = br.readLine();
                String email = br.readLine();
                if (phone == null || email == null) break;

                contacts.add(new Contact(
                        name.trim(),
                        phone.trim(),
                        email.trim()
                ));
            }
        } catch (IOException e) {
            // File may not exist initially
        }
    }

    private void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Contact c : contacts) {
                bw.write(c.getName()); bw.newLine();
                bw.write(c.getPhone()); bw.newLine();
                bw.write(c.getEmail()); bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving file.");
        }
    }

    // ===================== Admin Operations =====================
    @Override
    void addContact() {
        try {
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Phone: ");
            String phone = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            for (Contact c : contacts) {
                if (c.getPhone().equals(phone)) {
                    System.out.println("Phone number already exists.");
                    return;
                }
            }

            contacts.add(new Contact(name, phone, email));
            saveToFile();
            System.out.println("Contact added successfully.");
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    @Override
    void updateContact() {
        System.out.print("Enter name or phone number to update: ");
        String input = scanner.nextLine().trim();

        for (Contact c : contacts) {
            if (c.getName().equalsIgnoreCase(input) || c.getPhone().equals(input)){

                System.out.println("""
                1. Update Name
                2. Update Phone
                3. Update Email
                4. Update Name & Email
                5. Update Phone & Email
                6. Update Name & Phone
                """);

                try {
                    System.out.print("Choice: ");
                    int choice = Integer.parseInt(scanner.nextLine());

                    switch (choice) {
                        case 1 -> {
                            System.out.print("New name: ");
                            c.setName(scanner.nextLine().trim());
                        }
                        case 2 -> {
                            System.out.print("New phone: ");
                            c.setPhone(scanner.nextLine().trim());
                        }
                        case 3 -> {
                            System.out.print("New email: ");
                            c.setEmail(scanner.nextLine().trim());
                        }
                        case 4 -> {
                            System.out.print("New name: ");
                            c.setName(scanner.nextLine().trim());
                            System.out.print("New email: ");
                            c.setEmail(scanner.nextLine().trim());
                        }
                        case 5 -> {
                            System.out.print("New phone: ");
                            c.setPhone(scanner.nextLine().trim());
                            System.out.print("New email: ");
                            c.setEmail(scanner.nextLine().trim());
                        }
                        case 6 -> {
                            System.out.print("New name: ");
                            c.setName(scanner.nextLine().trim());
                            System.out.print("New phone: ");
                            c.setPhone(scanner.nextLine().trim());
                        }
                        default -> {
                            System.out.println("Invalid option.");
                            return;
                        }
                    }

                    saveToFile();
                    System.out.println("Contact updated successfully.");
                    return;

                } catch (NumberFormatException e) {
                    System.out.println("Invalid choice.");
                    return;
                }
            }
        }
        System.out.println("Contact not found.");
    }

    @Override
    void deleteContact() {
        System.out.print("Enter name or phone number to delete: ");
        String input = scanner.nextLine().trim();

        Iterator<Contact> it = contacts.iterator();
        while (it.hasNext()) {
            Contact c=it.next();
            if (c.getName().equalsIgnoreCase(input) || c.getPhone().equals(input)) {
                it.remove();
                saveToFile();
                System.out.println("Contact deleted.");
                return;
            }
        }
        System.out.println("Contact not found.");
    }

    // ===================== Client Operations =====================
    @Override
    void displayContacts() {
        if (contacts.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        contacts.sort(Comparator.comparing(
            Contact::getName,String.CASE_INSENSITIVE_ORDER
        ));
        System.out.println("----Contact List----");
        for (Contact c : contacts) {
            System.out.println(c.getName() + " | " + c.getPhone() + " | " + c.getEmail());
        }
    }

    @Override
    void searchContact() {
        System.out.print("Enter name or phone to search: ");
        String input = scanner.nextLine().trim();

        boolean found = false;
        for (Contact c : contacts) {
            if (c.getName().equalsIgnoreCase(input) || c.getPhone().equals(input)) {
                System.out.println(c.getName() + " | " + c.getPhone() + " | " + c.getEmail());
                found = true;
            }
        }
        if (!found) {
            System.out.println("Contact not found.");
        }
    }
}

// ===================== Main + Login + UI =====================
public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ContactOperations book = new ContactBook(scanner);

        while (true) {
            System.out.println("""
            ===== CONTACT BOOK SYSTEM =====
            1. Admin Login
            2. Client Login
            3. About Us
            4. Exit
            """);

            System.out.print("Select option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> adminMenu(book, scanner);
                case "2" -> clientMenu(book, scanner);
                case "3" -> aboutUs();
                case "4" -> {
                    System.out.println("Exiting system...");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ===================== Admin Menu =====================
    private static void adminMenu(ContactOperations book, Scanner scanner) {
        System.out.print("Admin username: ");
        String user = scanner.nextLine();
        System.out.print("Admin password: ");
        String pass = scanner.nextLine();

        if (!user.equals("nahom") || !pass.equals("nahom")) {
            System.out.println("Authentication failed.");
            return;
        }

        int choice;
        do {
            System.out.println("""
            --- ADMIN MENU ---
            1. Add Contact
            2. Display Contacts
            3. Search Contact
            4. Update Contact
            5. Delete Contact
            6. Logout
            """);

            System.out.print("Choice: ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> book.addContact();
                case 2 -> book.displayContacts();
                case 3 -> book.searchContact();
                case 4 -> book.updateContact();
                case 5 -> book.deleteContact();
                case 6 -> System.out.println("Logged out.");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 6);
    }

    // ===================== Client Menu =====================
    private static void clientMenu(ContactOperations book, Scanner scanner) {
        int choice;
        do {
            System.out.println("""
            --- CLIENT MENU ---
            1. Display Contacts
            2. Search Contact
            3. Logout
            """);

            System.out.print("Choice: ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> book.displayContacts();
                case 2 -> book.searchContact();
                case 3 -> System.out.println("Logged out.");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 3);
    }

    // ===================== About Us =====================
    private static void aboutUs() {
        System.out.println("""
        ===== ABOUT US =====
        Project: Contact Book Application
        Author: NAHOM BEKELE      
        Role: IT Student
        Purpose: Academic Project (Java OOP)
        """);
    }
}
