package se.lexicon.dao;

import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.Event;

import java.sql.*;

// Moves events between Java and the events table.
public class EventDao {

    // Saves an event as a new row and gives it the id MySQL made.
    public void save(Event event) throws SQLException {
        String sql = "INSERT INTO events (title, description,"
                + " start_time, end_time, location, capacity)"
                + " VALUES (?, ?, ?, ?, ?, ?)";


        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, event.getTitle());
            statement.setString(2, event.getDescription());
            // setObject turns a LocalDateTime into MySQL's DATETIME.
            statement.setObject(3, event.getStartTime());
            statement.setObject(4, event.getEndTime());
            statement.setString(5, event.getLocation());
            statement.setInt(6, event.getCapacity());

            statement.executeUpdate();

            // Store the id MySQL gave the new row.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    event.setId(keys.getInt(1));
                }
            }
        }
    }
}
