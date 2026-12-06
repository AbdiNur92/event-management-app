package se.lexicon.dao;
import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.Event;
import se.lexicon.model.Invitation;
import se.lexicon.model.InvitationStatus;
import se.lexicon.model.Participant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Moves invitations between Java and the invitations table.
// A row holds only the ids of its event and participant, so the
// find methods JOIN the other table to get the rest in one query.
public class InvitationDao {

    // Saves an invitation as a new row and gives it the id MySQL made.
    public void save(Invitation invitation) throws SQLException {
        String sql = "INSERT INTO invitations"
                + " (event_id, participant_id, status)"
                + " VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, invitation.getEvent().getId());
            statement.setInt(2, invitation.getParticipant().getId());
            // name() gives the enum value as text, e.g. "PENDING".
            statement.setString(3, invitation.getStatus().name());

            statement.executeUpdate();

            // Store the id MySQL gave the new row.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    invitation.setId(keys.getInt(1));
                }
            }
        }
    }

    // Saves an invitation's new status (accepted or declined).
    public void updateStatus(Invitation invitation) throws SQLException {
        String sql = "UPDATE invitations SET status = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, invitation.getStatus().name());
            statement.setInt(2, invitation.getId());
            statement.executeUpdate();
        }
    }

    // Loads the invitations to one event, each with its participant.
    public List<Invitation> findByEvent(Event event) throws SQLException {
        String sql = "SELECT i.id AS invitation_id, i.status,"
                + " p.id, p.name, p.email, p.organization"
                + " FROM invitations i"
                + " JOIN participants p ON p.id = i.participant_id"
                + " WHERE i.event_id = ?";
        List<Invitation> invitations = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, event.getId());

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Participant participant =
                            ParticipantDao.toParticipant(rows);
                    invitations.add(
                            toInvitation(rows, event, participant));
                }
            }
        }
        return invitations;
    }

    // Loads the invitations one participant has, each with its event.
    public List<Invitation> findByParticipant(Participant participant)
            throws SQLException {
        String sql = "SELECT i.id AS invitation_id, i.status,"
                + " e.id, e.title, e.description, e.start_time,"
                + " e.end_time, e.location, e.capacity"
                + " FROM invitations i"
                + " JOIN events e ON e.id = i.event_id"
                + " WHERE i.participant_id = ?";
        List<Invitation> invitations = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, participant.getId());

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Event event = EventDao.toEvent(rows);
                    invitations.add(
                            toInvitation(rows, event, participant));
                }
            }
        }
        return invitations;
    }

    // Builds an Invitation from the current row's id and status.
    private Invitation toInvitation(ResultSet row, Event event,
                                    Participant participant) throws SQLException {
        Invitation invitation = new Invitation(event, participant);
        invitation.setId(row.getInt("invitation_id"));
        // valueOf turns the text back into the enum, e.g. "ACCEPTED".
        invitation.setStatus(
                InvitationStatus.valueOf(row.getString("status")));
        return invitation;
    }
}
