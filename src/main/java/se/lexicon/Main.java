package se.lexicon;
import se.lexicon.dao.EventDao;
import se.lexicon.dao.InvitationDao;
import se.lexicon.dao.ParticipantDao;

import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main() {

        try (Connection connection = DatabaseConnection.getConnection()) {
            IO.println("Connected to " + connection.getCatalog());
        }
        catch (SQLException e) {
            IO.println("Could not connect: " + e.getMessage());
        }

        List<Participant> participants = new ArrayList<>();
        participants.add(new Individual("Astute", "astute@example.com"));
        participants.add(new Representative("Ms. Hathaway", "hathaway@brightbakery.se", "Bright Bakery"));
        for(Participant participant : participants){
            IO.println(participant.describe());
        }

        ParticipantDao participantDao = new ParticipantDao();
        for (Participant participant : participants) {
            try {
                participantDao.save(participant);
                IO.println("saved " + participant.getName()
                        + " with id " + participant.getId());
            }
            catch (SQLException e) {
                IO.println("Could not save: " + e.getMessage());
            }
        }

        try {
            for (Participant participant : participantDao.findAll()) {
                IO.println(participant.getId() + ". " + participant.describe());
            }
        }
        catch (SQLException e) {
            IO.println("Could not load: " + e.getMessage());
        }


        EventDao eventDao = new EventDao();
        InvitationDao invitationDao = new InvitationDao();
        try {
            Event meetup = new Event("Any Event", "pizza and short talks", LocalDateTime.of(2026, 12, 10, 18, 0), LocalDateTime.of(2026, 12, 10, 20, 0), "Room 4", 5);
            IO.println(meetup.describe());
            eventDao.save(meetup);
            IO.println("saved " + meetup.getTitle() + " with id " + meetup.getId());

            // Astute as saved in MySQL, so it has its real id.
            Participant astute = participantDao.findAll().get(0);
            Invitation invitation = new Invitation(meetup, astute);
            invitationDao.save(invitation);
            IO.println(invitation.describe()
                + ", saved with id " + invitation.getId());

            invitation.setStatus(InvitationStatus.ACCEPTED);
            invitationDao.updateStatus(invitation);
            IO.println(invitation.describe() + ", updated");

            // Read them back from MySQL to see what was saved.
            for (Invitation loaded : invitationDao.findByEvent(meetup)) {
                IO.println("from MySQL: " + loaded.describe());
            }
            // Every event Astute is invited to, with the event's id.
            for (Invitation loaded : invitationDao.findByParticipant(astute)) {
                IO.println("event " + loaded.getEvent().getId() + ": "
                        + loaded.describe());
            }
        }
        catch (IllegalArgumentException e){
            IO.println("Could not create the event: " + e.getMessage());
        }
        catch (SQLException e) {
            IO.println("Could not save the event: " + e.getMessage());
        }



        try {
            for (Event event : eventDao.findAll()) {
                IO.println(event.getId() + ". " + event.describe());
            }
        } catch (SQLException e) {
             IO.println("Could not load events: " + e.getMessage());
        }

        IO.println("The program is still running");

    }
}