package se.lexicon.model;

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


    public void setId(int id) {
        this.id = id;
    }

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

    public abstract String describe();

}
