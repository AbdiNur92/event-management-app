package se.lexicon.dao;

import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.Participant;
import se.lexicon.model.Representative;

import java.sql.*;

// saves participants in the participants table
public class ParticipantDao {

    public void save(Participant participant) throws SQLException {
        String sql = "INSERT INTO participants (name, email, organization) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, participant.getName());
            statement.setString(2, participant.getEmail());

            // Only a representative has an organization; an individual get NULL.

            if (participant instanceof Representative representative) {
                statement.setString(3, representative.getOrganization());
            } else {
                statement.setNull(3, Types.VARCHAR);
            }

            statement.executeUpdate();

            // Ask MYSQL which di it gave the new row, and store it in the object.

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    participant.setId((keys.getInt(1)));
                }
            }
        }
    }

}
