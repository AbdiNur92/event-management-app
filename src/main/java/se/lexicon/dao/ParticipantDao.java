package se.lexicon.dao;

import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.Individual;
import se.lexicon.model.Participant;
import se.lexicon.model.Representative;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Moves participants between Java and the participants table.
public class ParticipantDao {

    // Saves a participant as a new row and gives it the id MySQL made.
    public void save(Participant participant) throws SQLException {
        String sql = "INSERT INTO participants (name, email, organization) VALUES (?, ?, ?)";


        try (Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, participant.getName());
            statement.setString(2, participant.getEmail());

            // Only a representative has an organization; an individual gets NULL.

            if (participant instanceof Representative representative) {
                statement.setString(3, representative.getOrganization());
            } else {
                statement.setNull(3, Types.VARCHAR);
            }

            statement.executeUpdate();

            // Ask MySQL which id it gave the new row, and store it in the object.

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    participant.setId((keys.getInt(1)));
                }
            }
        }
    }

    // Loads every participant from the table.
    public List<Participant> findAll() throws SQLException {
        String sql = "SELECT id, name, email, organization " + "FROM participants ORDER BY id";
        List<Participant> participants = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                participants.add(toParticipant(rows));
            }
        }
        return participants;
    }

    // Turns the current row into an object: no organization (NULL)
    // means an Individual, otherwise a Representative.
    // Not private, because InvitationDao uses it too.
    static  Participant toParticipant (ResultSet row) throws SQLException {
        String name = row.getString("name");
        String email = row.getString("email");
        String organization = row.getString("organization");

        Participant participant;
        if (organization == null) {
            participant = new Individual(name, email);
        } else {
            participant = new Representative(name, email, organization);
        }
        participant.setId(row.getInt("id"));
        return participant;
    }



}
