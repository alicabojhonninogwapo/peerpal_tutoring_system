package peerpal.ui;

import peerpal.dao.TutoringSessionDao;
import peerpal.dao.UserDao;
import peerpal.model.TutoringSession;
import peerpal.model.User;

import java.util.List;
import java.util.Scanner;

/**
 * Teacher dashboard. Teachers can monitor tutoring activity and view
 * approved students and tutors. They cannot change bookings or user accounts.
 */
public class TeacherMenu extends RoleMenu {

    private static final String[] SESSION_STATUSES = {
            "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED"
    };

    private final TutoringSessionDao sessionDao;

    public TeacherMenu(User user, Scanner scanner, UserDao userDao,
                       TutoringSessionDao sessionDao) {
        super(user, scanner, userDao);
        this.sessionDao = sessionDao;
    }

    @Override
    protected String title() {
        return "Teacher";
    }

    @Override
    public void show() {
        System.out.println("\nLogin successful! Welcome, " + user.username() + " (Teacher).");
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Teacher Dashboard ---");
            System.out.println("Username : " + user.username());
            System.out.println("Role     : " + user.roles());
            System.out.println("Status   : " + user.status());
            if ("PENDING".equalsIgnoreCase(user.status())) {
                System.out.println("Your account is waiting for admin approval.");
            }

            System.out.println("\n1. View my profile");
            System.out.println("2. View all tutoring sessions");
            System.out.println("3. Filter sessions by status");
            System.out.println("4. View approved tutors");
            System.out.println("5. View approved students");
            System.out.println("6. View session summary");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> viewProfile();
                case "2" -> viewAllSessions();
                case "3" -> filterSessionsByStatus();
                case "4" -> viewPeopleByRole("TUTOR", "Approved Tutors");
                case "5" -> viewPeopleByRole("STUDENT", "Approved Students");
                case "6" -> viewSessionSummary();
                case "0" -> {
                    System.out.println("You have been logged out.");
                    loggedIn = false;
                }
                default -> System.out.println("Invalid choice. Please enter 0 to 6.");
            }
        }
    }

    private void viewProfile() {
        System.out.println("\n--- Teacher Profile ---");
        System.out.println("ID       : " + user.id());
        System.out.println("Username : " + user.username());
        System.out.println("Role     : " + user.roles());
        System.out.println("Status   : " + user.status());
    }

    private void viewAllSessions() {
        System.out.println("\n--- All Tutoring Sessions ---");
        printSessionTable(sessionDao.getAllSessions());
    }

    private void filterSessionsByStatus() {
        System.out.println("\n--- Filter Sessions by Status ---");
        for (int i = 0; i < SESSION_STATUSES.length; i++) {
            System.out.println((i + 1) + ". " + SESSION_STATUSES[i]);
        }
        System.out.println("0. Cancel");
        int choice = readIntInput("Choose status: ");
        if (choice == 0) {
            System.out.println("Filter cancelled.");
            return;
        }
        if (choice < 1 || choice > SESSION_STATUSES.length) {
            System.out.println("Invalid status choice.");
            return;
        }
        String status = SESSION_STATUSES[choice - 1];
        System.out.println("\n--- " + status + " Sessions ---");
        printSessionTable(sessionDao.getSessionsByStatus(status));
    }

    private void viewPeopleByRole(String role, String heading) {
        List<User> people = userDao.getApprovedUsersByRole(role);
        System.out.println("\n--- " + heading + " ---");
        AdminMenu.printUserTable(people);
    }

    private void viewSessionSummary() {
        List<TutoringSession> sessions = sessionDao.getAllSessions();
        int pending = 0;
        int confirmed = 0;
        int completed = 0;
        int cancelled = 0;

        for (TutoringSession session : sessions) {
            switch (session.status().toUpperCase()) {
                case "PENDING" -> pending++;
                case "CONFIRMED" -> confirmed++;
                case "COMPLETED" -> completed++;
                case "CANCELLED" -> cancelled++;
                default -> { }
            }
        }

        System.out.println("\n--- Tutoring Session Summary ---");
        System.out.println("Total sessions : " + sessions.size());
        System.out.println("Pending        : " + pending);
        System.out.println("Confirmed      : " + confirmed);
        System.out.println("Completed      : " + completed);
        System.out.println("Cancelled      : " + cancelled);
    }
}
