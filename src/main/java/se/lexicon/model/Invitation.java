package se.lexicon.model;

// One participant's invitation to one event, with their answer.
public class Invitation {

    //--- fields ---
    private int id;
    private Event event;
    private Participant participant;
    private InvitationStatus status;


    //--- constructor ---
    // A new invitation starts as PENDING, until the participant answers.
    public Invitation(Event event, Participant participant){
        this.event = event;
        this.participant = participant;
        this.status = InvitationStatus.PENDING;
    }

    //--- getters ---
    public int getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public Participant getParticipant() {
        return participant;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    //--- setters ---
    // The id comes from MySQL, so InvitationDao sets it.
    public void setId(int id) {
        this.id = id;
    }

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }

    //--- methods ---
    // A one-line summary, e.g. Astute is invited to Any Event (PENDING).
    public String describe() {
        return participant.getName() + " is invited to " + event.getTitle() + " (" + status + ")";
    }
}
