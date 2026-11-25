package peerpal.ui;

import peerpal.dao.TutoringSessionDao;
import peerpal.dao.UserDao;
import peerpal.model.User;

import java.util.List;
import java.util.Scanner;

/**
 * Dashboard shown to users with the STUDENT role after successful login.
 * Students can browse approved tutors, book a tutoring session (the core
 * business process, logged as SESSION_BOOKED) and review their sessions.
 */
public class StudentMenu extends RoleMenu {

    private static final int MAX_SUBJECT_LENGTH = 20;

    private final TutoringSessionDao sessionDao;

    public StudentMenu(User user, Scanner scanner, UserDao userDao, TutoringSessionDao sessionDao) {
        super(user, scanner, userDao);
        this.sessionDao = sessionDao;
    }

    @Override
    protected String title() {
        return "Student";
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
            System.out.println("2. View available tutors");
            System.out.println("3. Book a tutoring session");
            System.out.println("4. View my sessions");
            System.out.println("5. Logout");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> viewProfile();
                case "2" -> viewTutors();
                case "3" -> bookSession();
                case "4" -> viewMySessions();
                case "5" -> {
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

    private void viewTutors() {
        System.out.println("\n--- Available Tutors ---");
        AdminMenu.printUserTable(userDao.getApprovedUsersByRole("TUTOR"));
    }

    /**
     * Core business process: shows the approved tutors, asks for a tutor ID
     * and a subject, then saves a PENDING session. Entering 0 cancels.
     */
    private void bookSession() {
        System.out.println("\n--- Book a Tutoring Session ---");

        if (!"APPROVED".equals(user.status())) {
            System.out.println("Your account must be APPROVED before you can book a session.");
            return;
        }

        List<User> tutors = userDao.getApprovedUsersByRole("TUTOR");
        AdminMenu.printUserTable(tutors);
        if (tutors.isEmpty()) {
            System.out.println("No approved tutors are available right now.");
            return;
        }

        User tutor = null;
        while (tutor == null) {
            int tutorId = readIntInput("Enter the Tutor ID to book (0 to cancel): ");
            if (tutorId == 0) {
                System.out.println("Booking cancelled.");
                return;
            }
            for (User t : tutors) {
                if (t.id() == tutorId) {
                    tutor = t;
                    break;
                }
            }
            if (tutor == null) {
                System.out.println("Tutor ID " + tutorId + " is not in the list. Please try again.");
            }
        }

        String subject = "";
        while (subject.isEmpty()) {
            System.out.print("Enter the subject (max " + MAX_SUBJECT_LENGTH + " characters, 0 to cancel): ");
            subject = scanner.nextLine().trim();
            if (subject.equals("0")) {
                System.out.println("Booking cancelled.");
                return;
            }
            if (subject.isEmpty()) {
                System.out.println("Subject cannot be empty.");
            } else if (subject.length() > MAX_SUBJECT_LENGTH) {
                System.out.println("Subject is too long (max " + MAX_SUBJECT_LENGTH + " characters).");
                subject = "";
            }
        }

        int sessionId = sessionDao.bookSession(user.id(), tutor.id(), tutor.username(), subject);
        if (sessionId > 0) {
            System.out.println("SUCCESS: Session #" + sessionId + " booked with " + tutor.username()
                    + " (status PENDING).");
        } else {
            System.out.println("Booking failed. Please try again.");
        }
    }

    private void viewMySessions() {
        System.out.println("\n--- My Sessions ---");
        printSessionTable(sessionDao.getSessionsByStudent(user.id()));
    }
}
