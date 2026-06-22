import auth.AuthService;
import auth.UserManager;
import auth.Member;
import auth.User;

import java.util.List;
import java.util.Scanner;


public class App {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        UserManager userManager = new UserManager();
        AuthService authService = new AuthService(userManager);

        // Create a default admin so we can test admin features
        userManager.registerAdmin("ilyes@master.com", "ilyes123");

        int choice;

        do {
            // Print the menu
            System.out.println("\n=============================");
            System.out.println("   Authentication Library    ");
            System.out.println("=============================");
            System.out.println("1 - Register a new user");
            System.out.println("2 - Login");
            System.out.println("3 - Change password");
            System.out.println("4 - Remove a user");
            System.out.println("5 - Modify user email");
            System.out.println("6 - Modify user role");
            System.out.println("7 - List all users");
            System.out.println("0 - Exit");
            System.out.println("=============================");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {

                case 1:
                    System.out.print("Enter email: ");
                    String regEmail = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String regPassword = scanner.nextLine();

                    Member newUser = userManager.registerUser(regEmail, regPassword);
                    if (newUser != null) {
                        System.out.println("User registered successfully: " + newUser.getEmail());
                    }
                    break;

                case 2:
                    System.out.print("Enter email: ");
                    String loginEmail = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String loginPassword = scanner.nextLine();

                    User loggedIn = authService.login(loginEmail, loginPassword);
                    if (loggedIn != null) {
                        System.out.println("Welcome! Role: " + loggedIn.getRole());
                        System.out.println("Permissions: " + loggedIn.getPermissionsDescription());
                    }
                    break;

                case 3:
                    System.out.print("Enter your email: ");
                    String cpEmail = scanner.nextLine();
                    System.out.print("Enter current password: ");
                    String cpOld = scanner.nextLine();
                    System.out.print("Enter new password: ");
                    String cpNew = scanner.nextLine();

                    boolean changed = userManager.changePassword(cpEmail, cpOld, cpNew);
                    if (changed) {
                        System.out.println("Password changed successfully.");
                    }
                    break;

                case 4:
                    System.out.print("Enter your admin email: ");
                    String rmAdminEmail = scanner.nextLine();
                    User rmAdmin = userManager.findByEmail(rmAdminEmail);

                    if (rmAdmin == null) {
                        System.out.println("Admin not found.");
                        break;
                    }

                    System.out.print("Enter email of user to remove: ");
                    String rmTarget = scanner.nextLine();

                    boolean removed = userManager.removeUser(rmAdmin, rmTarget);
                    if (removed) {
                        System.out.println("User removed successfully.");
                    }
                    break;

                case 5:
                    System.out.print("Enter your admin email: ");
                    String meAdminEmail = scanner.nextLine();
                    User meAdmin = userManager.findByEmail(meAdminEmail);

                    if (meAdmin == null) {
                        System.out.println("Admin not found.");
                        break;
                    }

                    System.out.print("Enter current email of the user: ");
                    String meOldEmail = scanner.nextLine();
                    System.out.print("Enter new email: ");
                    String meNewEmail = scanner.nextLine();

                    boolean emailUpdated = userManager.updateEmail(meAdmin, meOldEmail, meNewEmail);
                    if (emailUpdated) {
                        System.out.println("Email updated successfully.");
                    }
                    break;

                case 6:
                    System.out.print("Enter your admin email: ");
                    String mrAdminEmail = scanner.nextLine();
                    User mrAdmin = userManager.findByEmail(mrAdminEmail);

                    if (mrAdmin == null) {
                        System.out.println("Admin not found.");
                        break;
                    }

                    System.out.print("Enter email of user to update: ");
                    String mrTarget = scanner.nextLine();
                    System.out.print("Enter new role (USER / ADMIN): ");
                    String mrNewRole = scanner.nextLine().toUpperCase();

                    boolean roleUpdated = userManager.updateRole(mrAdmin, mrTarget, mrNewRole);
                    if (roleUpdated) {
                        System.out.println("Role updated successfully.");
                    }
                    break;

                case 7:
                    System.out.print("Enter your admin email: ");
                    String listAdminEmail = scanner.nextLine();
                    User listAdmin = userManager.findByEmail(listAdminEmail);

                    if (listAdmin == null) {
                        System.out.println("Admin not found.");
                        break;
                    }

                    List<User> allUsers = userManager.listAllUsers(listAdmin);
                    if (allUsers != null) {
                        System.out.println("\n--- Registered Users ---");
                        for (User u : allUsers) {
                            System.out.println(u.toString());
                        }
                        System.out.println("Total: " + allUsers.size() + " user(s).");
                    }
                    break;

                case 0:
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number from the menu.");
                    break;
            }

        } while (choice != 0);

        scanner.close();
    }
}