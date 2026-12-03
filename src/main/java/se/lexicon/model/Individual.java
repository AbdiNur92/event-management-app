package se.lexicon.model;

public class Individual extends Participant {


    //---- constructor ---

    public Individual(String name, String email) {
        super(name, email);
    }


    //---- methods ---

    @Override
    public String describe() {
        return getName() + " (" + getEmail() + ")";
    }

}
