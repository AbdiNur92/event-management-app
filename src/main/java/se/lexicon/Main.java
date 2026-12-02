package se.lexicon;

import se.lexicon.model.Event;
import java.time.LocalDateTime;

public class Main {
    static void main() {
        Event meetup = new Event("Java meetup", "pizza and short talks", LocalDateTime.of(2026, 12, 10, 18, 0), LocalDateTime.of(2026, 12, 10, 20, 0), "Room 4", 30);
        IO.println(meetup.describe());

    }
}