package se.lexicon.model;

// Someone who can be invited to events. Abstract: every participant
// is an Individual or a Representative.
public abstract class Participant {


    //--- fields ---
    private int id;
    private String name;
    private String email;


    //--- constructor ---
    public Participant(String name, String email){
        setName(name);
        setEmail(email);
    }

    //--- getters ---
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    //--- setters ---
    // The id comes from MySQL, so ParticipantDao sets it.
    public void setId(int id) {
        this.id = id;
    }

    // The setters refuse a blank name or an email without @, so a
    // participant can't hold bad data.
    public void setName(String name) {
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Name cannot be blank");
        }
        this.name = name;
    }

    public void setEmail(String email) {
        if(email == null || !email.contains("@")){
            throw new IllegalArgumentException("Email address must contain @");
        }
        this.email = email;
    }

    //--- methods ---
    // Each kind of participant describes itself in its own way
    // (Individual and Representative override it).
    public abstract String describe();

}
