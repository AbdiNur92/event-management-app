package se.lexicon;

import se.lexicon.model.Event;
import se.lexicon.model.Individual;
import se.lexicon.model.Participant;
import se.lexicon.model.Representative;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main() {
        try {
            Event meetup = new Event("Any Event", "pizza and short talks", LocalDateTime.of(2026, 12, 10, 18, 0), LocalDateTime.of(2026, 12, 10, 20, 0), "Room 4", 5);
            IO.println(meetup.describe());
        }
        catch (IllegalArgumentException e){
            IO.println("Could not create the event: " + e.getMessage());
        }
        List<Participant> participants = new ArrayList<>();
        participants.add(new Individual("Astute", "astute@example.com"));
        participants.add(new Representative("Ms. Hathaway", "hathaway@brightbakery.se", "Bright Bakery"));
        for(Participant participant : participants){
            IO.println(participant.describe());
        }


        IO.println("The program is still running");

    }
}