package se.lexicon.dao;

import se.lexicon.db.DatabaseConnection;
import se.lexicon.model.Event;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    // Loads every event from the table.
    public List<Event> findAll() throws SQLException {
        String sql = "SELECT id, title, description, start_time,"
                + " end_time, location, capacity"
                + " FROM events ORDER BY id";
        List<Event> events = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                events.add(toEvent(rows));
            }
        }
        return events;
    }

    // Deletes an event. MySQL deletes its invitations too, because
    // of ON DELETE CASCADE in schema.sql.
    public void delete(Event event) throws SQLException {
        String sql = "DELETE FROM events WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, event.getId());
            statement.executeUpdate();
        }
    }

    // Turns the current row into an Event.
    // Not private, because InvitationDao uses it too.
    static Event toEvent(ResultSet row) throws SQLException {
        Event event = new Event(
                row.getString("title"),
                row.getString("description"),
                row.getObject("start_time", LocalDateTime.class),
                row.getObject("end_time", LocalDateTime.class),
                row.getString("location"),
                row.getInt("capacity"));
        event.setId(row.getInt("id"));
        return event;
    }
}
