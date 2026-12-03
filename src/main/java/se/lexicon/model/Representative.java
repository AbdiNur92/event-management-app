package se.lexicon.model;

public class Representative extends Participant {


    //--- fields ---
    private String organization;


    //--- constructure ---
    public Representative(String name, String email, String organization){
        super(name, email);
        setOrganization(organization);
    }


    //--- getters ---

    public String getOrganization() {
        return organization;
    }


    //--- setters ---

    public void setOrganization(String organization) {
        if(organization == null || organization.isBlank()){
            throw new IllegalArgumentException("organization can not be blank");
        }
        this.organization = organization;
    }


    //--- methods ---
    @Override
    public String describe(){
        return getName() + " (" + getEmail() + ") from " + getOrganization();
    }

}
