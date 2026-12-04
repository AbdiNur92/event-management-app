package se.lexicon.model;

public class Invitation {

    //--- fields ---
    private int id;
    private Event event;
    private Participant participant;
    private InvitationStatus status;


    //--- constructor ---
    public Invitation(Event event, Participant participant){
        this.event = event;
        this.participant = participant;
        this.status = InvitationStatus.PENDING;
    }

    //--- getters ---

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

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }

    //--- methods ---

    public String describe() {
        return participant.getName() + " is invited to " + event.getTitle() + " (" + status + ")";
    }
}
