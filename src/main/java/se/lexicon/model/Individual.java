package se.lexicon.model;

// A participant who comes as themselves.
public class Individual extends Participant {


    //--- constructor ---
    public Individual(String name, String email) {
        super(name, email);
    }


    //--- methods ---
    // Name and email, e.g. Astute (astute@example.com).
    @Override
    public String describe() {
        return getName() + " (" + getEmail() + ")";
    }

}
