package se.lexicon.dao;
import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.Invitation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Moves invitations between Java and the invitations table.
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
}
