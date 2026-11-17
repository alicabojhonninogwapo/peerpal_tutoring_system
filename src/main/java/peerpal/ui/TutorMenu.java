package peerpal.ui;

import peerpal.dao.TutoringSessionDao;
import peerpal.dao.UserDao;
import peerpal.model.TutoringSession;
import peerpal.model.User;

import java.util.List;
import java.util.Scanner;

/**
 * Dashboard shown to users with the TUTOR role after successful login.
 * Tutors review the sessions booked with them and move each session through
 * its lifecycle (logged as SESSION_UPDATED).
 */
public class TutorMenu extends RoleMenu {

    /** Statuses a session is allowed to have (matches the CHECK constraint). */
    private static final String[] VALID_STATUSES = {"PENDING", "CONFIRMED", "COMPLETED", "CANCELLED"};

    private final TutoringSessionDao sessionDao;

    public TutorMenu(User user, Scanner scanner, UserDao userDao, TutoringSessionDao sessionDao) {
        super(user, scanner, userDao);
        this.sessionDao = sessionDao;
    }

    @Override
    protected String title() {
        return "Tutor";
    }

    @Override
    public void show() {
        System.out.println("\nLogin successful! Welcome, " + user.username() + " (" + title() + ").");

        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("--- " + title() + " Dashboard ---");
            System.out.println("Username : " + user.username());
            System.out.println("Role     : " + user.roles());
            System.out.println("Status   : " + user.status());
            if ("PENDING".equals(user.status())) {
                System.out.println("(Your account is still waiting for approval.)");
            }
            System.out.println();
            System.out.println("1. View my profile");
            System.out.println("2. View my sessions");
            System.out.println("3. Update session status");
            System.out.println("4. Logout");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> viewProfile();
                case "2" -> viewMySessions();
                case "3" -> updateSessionStatus();
                case "4" -> {
                    System.out.println("You have been logged out.");
                    loggedIn = false;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void viewProfile() {
        System.out.println("\n--- Profile ---");
        System.out.println("ID       : " + user.id());
        System.out.println("Username : " + user.username());
        System.out.println("Role     : " + user.roles());
        System.out.println("Status   : " + user.status());
    }

    private void viewMySessions() {
        System.out.println("\n--- My Sessions ---");
        printSessionTable(sessionDao.getSessionsByTutor(user.id()));
    }

    /**
     * Lifecycle / state change: pick one of my sessions and give it a new status.
     * Entering 0 at any step cancels.
     */
    private void updateSessionStatus() {
        System.out.println("\n--- Update Session Status ---");
        List<TutoringSession> sessions = sessionDao.getSessionsByTutor(user.id());
        printSessionTable(sessions);
        if (sessions.isEmpty()) {
            return;
        }

        TutoringSession target = null;
        while (target == null) {
            int sessionId = readIntInput("Enter the Session ID to update (0 to cancel): ");
            if (sessionId == 0) {
                System.out.println("Update cancelled.");
                return;
            }
            for (TutoringSession s : sessions) {
                if (s.id() == sessionId) {
                    target = s;
                    break;
                }
            }
            if (target == null) {
                System.out.println("Session ID " + sessionId + " is not one of your sessions. Please try again.");
            }
        }

        String newStatus = readValidStatus();
        if (newStatus == null) {
            System.out.println("Update cancelled.");
            return;
        }
        if (newStatus.equals(target.status())) {
            System.out.println("Session #" + target.id() + " is already " + newStatus + ". No change made.");
            return;
        }

        if (sessionDao.updateStatus(target.id(), user.id(), newStatus)) {
            System.out.println("SUCCESS: Session #" + target.id() + " is now " + newStatus + ".");
        } else {
            System.out.println("Update failed. Please try again.");
        }
    }

    /** Asks for a status until a valid one is typed (not case-sensitive); null if 0 was entered. */
    private String readValidStatus() {
        while (true) {
            System.out.print("Enter new status (" + String.join(", ", VALID_STATUSES) + ", or 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }
            for (String status : VALID_STATUSES) {
                if (status.equalsIgnoreCase(input)) {
                    return status;
                }
            }
            System.out.println("Invalid status. Please choose one of: " + String.join(", ", VALID_STATUSES) + ".");
        }
    }
}
