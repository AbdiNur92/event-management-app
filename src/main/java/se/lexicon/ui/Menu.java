package se.lexicon.ui;

import se.lexicon.model.Event;
import se.lexicon.model.Individual;
import se.lexicon.model.Invitation;
import se.lexicon.model.InvitationStatus;
import se.lexicon.model.Participant;
import se.lexicon.model.Representative;
import se.lexicon.service.EventService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

// The console menu: it reads what the user types, asks EventService
// to do it, and prints the result.
public class Menu {

    //--- fields ---
    private final EventService service = new EventService();

    //--- the menu loop ---
    // Shows the menu and runs the chosen option, again and again,
    // until the user chooses 0.
    public void run() {
        while (true) {
            printMenu();
            String choice = IO.readln("Choose: ");

            // readln gives null when the console has no more input.
            if (choice == null || choice.trim().equals("0")) {
                IO.println("Goodbye!");
                return;
            }

            // An option either works, or throws an exception with a
            // message. The message is printed here, so one mistake
            // doesn't stop the app.
            try {
                switch (choice.trim()) {
                    case "1" -> registerParticipant();
                    case "2" -> showParticipants();
                    case "3" -> createEvent();
                    case "4" -> showUpcomingEvents();
                    case "5" -> inviteParticipant();
                    case "6" -> answerInvitation();
                    case "7" -> showInvitationsForEvent();
                    case "8" -> showEventsForParticipant();
                    case "9" -> deleteEvent();
                    default -> IO.println(
                            "Please choose a number from the menu.");
                }
            } catch (SQLException e) {
                IO.println("Database error: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                IO.println("Could not do that: " + e.getMessage());
            }
        }
    }

    // Prints the options.
    private void printMenu() {
        IO.println();
        IO.println("=== Event Management ===");
        IO.println("1. Register a participant");
        IO.println("2. Show all participants");
        IO.println("3. Create an event");
        IO.println("4. Show upcoming events");
        IO.println("5. Invite a participant to an event");
        IO.println("6. Accept or decline an invitation");
        IO.println("7. Show the invitations for an event");
        IO.println("8. Show the events for a participant");
        IO.println("9. Delete an event");
        IO.println("0. Exit");
    }

    //--- the options ---
    // 1. Asks for a name, an email and maybe an organization.
    private void registerParticipant() throws SQLException {
        String name = readText("Name: ");
        String email = readText("Email: ");
        String organization =
                readText("Organization (leave empty for an individual): ");

        // Both kinds fit in a Participant variable (polymorphism).
        Participant participant;
        if (organization.isEmpty()) {
            participant = new Individual(name, email);
        } else {
            participant = new Representative(name, email, organization);
        }

        service.registerParticipant(participant);
        IO.println("Registered " + participant.describe()
                + " with id " + participant.getId());
    }

    // 2. Lists every participant with their id.
    private void showParticipants() throws SQLException {
        List<Participant> participants = service.allParticipants();
        if (participants.isEmpty()) {
            IO.println("No participants yet.");
        }
        for (Participant participant : participants) {
            IO.println(participant.getId() + ". " + participant.describe());
        }
    }

    // 3. Asks for the event's details and saves it.
    private void createEvent() throws SQLException {
        String title = readText("Title: ");
        String description = readText("Description: ");
        LocalDateTime startTime =
                readDateTime("Starts (yyyy-MM-dd HH:mm): ");
        LocalDateTime endTime = readDateTime("Ends (yyyy-MM-dd HH:mm): ");
        String location = readText("Location: ");
        int capacity = readNumber("Capacity: ");

        // Event's constructor checks the title, the times and the capacity.
        Event event = new Event(title, description, startTime, endTime,
                location, capacity);
        service.createEvent(event);
        IO.println("Created " + event.describe()
                + " with id " + event.getId());
    }

    // 4. Lists the events that haven't started yet.
    private void showUpcomingEvents() throws SQLException {
        printEvents(service.upcomingEvents());
    }

    // 5. Asks which event and which participant, then invites them.
    private void inviteParticipant() throws SQLException {
        printEvents(service.upcomingEvents());
        Event event = service.findEvent(readNumber("Event id: "));
        showParticipants();
        Participant participant =
                service.findParticipant(readNumber("Participant id: "));

        Invitation invitation = service.invite(event, participant);
        IO.println("Sent: " + invitation.describe());
    }

    // 6. Asks which invitation, then saves the answer.
    private void answerInvitation() throws SQLException {
        Event event = chooseEvent();
        for (Invitation invitation : service.invitationsFor(event)) {
            IO.println(invitation.getId() + ". " + invitation.describe());
        }
        Invitation invitation =
                service.findInvitation(event, readNumber("Invitation id: "));

        String answer = readText("Accept or decline? (a/d): ");
        if (answer.equalsIgnoreCase("a")) {
            service.respond(invitation, InvitationStatus.ACCEPTED);
        } else if (answer.equalsIgnoreCase("d")) {
            service.respond(invitation, InvitationStatus.DECLINED);
        } else {
            throw new IllegalArgumentException("Please answer a or d");
        }
        IO.println("Saved: " + invitation.describe());
    }

    // 7. Shows an event's invitations, one list per status.
    private void showInvitationsForEvent() throws SQLException {
        Event event = chooseEvent();
        IO.println(event.describe());

        // The ACCEPTED list is the attendance list.
        for (InvitationStatus status : InvitationStatus.values()) {
            List<Invitation> invitations =
                    service.invitationsWithStatus(event, status);
            IO.println(status + " (" + invitations.size() + "):");
            for (Invitation invitation : invitations) {
                IO.println("  " + invitation.getParticipant().describe());
            }
        }
        IO.println("Available spots: " + service.availableSpots(event));
    }

    // 8. Shows the events one participant is invited to.
    private void showEventsForParticipant() throws SQLException {
        showParticipants();
        Participant participant =
                service.findParticipant(readNumber("Participant id: "));

        List<Invitation> invitations = service.invitationsOf(participant);
        if (invitations.isEmpty()) {
            IO.println(participant.getName()
                    + " isn't invited to any events yet.");
        }
        for (Invitation invitation : invitations) {
            IO.println(invitation.getEvent().describe()
                    + ": " + invitation.getStatus());
        }
    }

    // 9. Deletes an event and its invitations.
    private void deleteEvent() throws SQLException {
        Event event = chooseEvent();
        service.deleteEvent(event);
        IO.println("Deleted " + event.getTitle() + " and its invitations.");
    }

    //--- helpers ---
    // Lists every event and asks which one.
    private Event chooseEvent() throws SQLException {
        printEvents(service.allEvents());
        return service.findEvent(readNumber("Event id: "));
    }

    // Prints events with their ids.
    private void printEvents(List<Event> events) {
        if (events.isEmpty()) {
            IO.println("No events.");
        }
        for (Event event : events) {
            IO.println(event.getId() + ". " + event.describe());
        }
    }

    // Reads one line, without spaces at the ends.
    private String readText(String prompt) {
        String line = IO.readln(prompt);
        if (line == null) {
            return "";
        }
        return line.trim();
    }

    // Reads a whole number. Anything else becomes an
    // IllegalArgumentException with a clear message.
    private int readNumber(String prompt) {
        String text = readText(prompt);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "\"" + text + "\" is not a whole number");
        }
    }

    // Reads a date and time like 2026-12-10 18:00.
    private LocalDateTime readDateTime(String prompt) {
        String text = readText(prompt);
        try {
            return LocalDateTime.parse(text, Event.DATE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + text
                    + "\" is not a date and time like 2026-12-10 18:00");
        }
    }
}
