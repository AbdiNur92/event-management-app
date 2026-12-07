package se.lexicon.service;

import se.lexicon.dao.EventDao;
import se.lexicon.dao.InvitationDao;
import se.lexicon.dao.ParticipantDao;
import se.lexicon.model.Event;
import se.lexicon.model.Invitation;
import se.lexicon.model.InvitationStatus;
import se.lexicon.model.Participant;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

// The app's rules for participants, events and invitations.
// The menu asks this class to do things, and this class uses the
// DAOs to read and write the database. A broken rule throws an
// IllegalStateException, and the menu prints its message.
public class EventService {

    //--- fields ---
    private final ParticipantDao participantDao = new ParticipantDao();
    private final EventDao eventDao = new EventDao();
    private final InvitationDao invitationDao = new InvitationDao();

    //--- participants ---
    // Saves a new participant. Two participants can't share an email.
    public void registerParticipant(Participant participant)
            throws SQLException {
        boolean emailTaken = participantDao.findAll().stream()
                .anyMatch(other -> other.getEmail()
                        .equalsIgnoreCase(participant.getEmail()));
        if (emailTaken) {
            throw new IllegalStateException(
                    participant.getEmail() + " is already registered");
        }
        participantDao.save(participant);
    }

    // Every participant, in the order they were registered.
    public List<Participant> allParticipants() throws SQLException {
        return participantDao.findAll();
    }

    // Finds the participant with this id, or throws if there is none.
    public Participant findParticipant(int id) throws SQLException {
        return participantDao.findAll().stream()
                .filter(participant -> participant.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No participant with id " + id));
    }

    //--- events ---
    // Saves a new event.
    public void createEvent(Event event) throws SQLException {
        eventDao.save(event);
    }

    // Every event, sorted by start time.
    public List<Event> allEvents() throws SQLException {
        return eventDao.findAll().stream()
                .sorted(Comparator.comparing(Event::getStartTime))
                .toList();
    }

    // The events that haven't started yet, sorted by start time.
    public List<Event> upcomingEvents() throws SQLException {
        LocalDateTime now = LocalDateTime.now();
        return allEvents().stream()
                .filter(event -> event.getStartTime().isAfter(now))
                .toList();
    }

    // Finds the event with this id, or throws if there is none.
    public Event findEvent(int id) throws SQLException {
        return eventDao.findAll().stream()
                .filter(event -> event.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No event with id " + id));
    }

    // Deletes an event together with its invitations.
    public void deleteEvent(Event event) throws SQLException {
        eventDao.delete(event);
    }

    //--- invitations ---
    // Invites a participant to an event.
    // Nobody can be invited twice to the same event.
    public Invitation invite(Event event, Participant participant)
            throws SQLException {
        boolean alreadyInvited = invitationDao.findByEvent(event).stream()
                .anyMatch(invitation -> invitation.getParticipant().getId()
                        == participant.getId());
        if (alreadyInvited) {
            throw new IllegalStateException(participant.getName()
                    + " is already invited to " + event.getTitle());
        }
        Invitation invitation = new Invitation(event, participant);
        invitationDao.save(invitation);
        return invitation;
    }

    // Every invitation to one event.
    public List<Invitation> invitationsFor(Event event) throws SQLException {
        return invitationDao.findByEvent(event);
    }

    // Finds one of an event's invitations by its id, or throws.
    public Invitation findInvitation(Event event, int id)
            throws SQLException {
        return invitationDao.findByEvent(event).stream()
                .filter(invitation -> invitation.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No invitation with id " + id
                                + " for " + event.getTitle()));
    }

    // Accepts or declines an invitation. Accepting is refused when
    // the event has no spots left, so an event is never overbooked.
    public void respond(Invitation invitation, InvitationStatus answer)
            throws SQLException {
        boolean takesASpot = answer == InvitationStatus.ACCEPTED
                && invitation.getStatus() != InvitationStatus.ACCEPTED;
        if (takesASpot && availableSpots(invitation.getEvent()) == 0) {
            throw new IllegalStateException(
                    invitation.getEvent().getTitle() + " is full");
        }
        invitation.setStatus(answer);
        invitationDao.updateStatus(invitation);
    }

    // An event's invitations with one status,
    // e.g. ACCEPTED for the attendance list.
    public List<Invitation> invitationsWithStatus(Event event,
                                                  InvitationStatus status) throws SQLException {
        return invitationDao.findByEvent(event).stream()
                .filter(invitation -> invitation.getStatus() == status)
                .toList();
    }

    // How many more can accept: the capacity minus those who accepted.
    public int availableSpots(Event event) throws SQLException {
        return event.getCapacity() - invitationsWithStatus(
                event, InvitationStatus.ACCEPTED).size();
    }

    // A participant's invitations, sorted by when the event starts.
    public List<Invitation> invitationsOf(Participant participant)
            throws SQLException {
        return invitationDao.findByParticipant(participant).stream()
                .sorted(Comparator.comparing(
                        invitation -> invitation.getEvent().getStartTime()))
                .toList();
    }
}