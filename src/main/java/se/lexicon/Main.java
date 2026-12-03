package se.lexicon;

import se.lexicon.model.Event;
import se.lexicon.model.Individual;
import se.lexicon.model.Participant;

import java.time.LocalDateTime;

public class Main {
    static void main() {
        try {
            Event meetup = new Event("Any Event", "pizza and short talks", LocalDateTime.of(2026, 12, 10, 18, 0), LocalDateTime.of(2026, 12, 10, 20, 0), "Room 4", 5);
            IO.println(meetup.describe());
        }
        catch (IllegalArgumentException e){
            IO.println("Could not create the event: " + e.getMessage());
        }

        Individual someone = new Individual("", "astute@example.com");
        IO.println(someone.describe());
        IO.println("The program is still running");

    }
}