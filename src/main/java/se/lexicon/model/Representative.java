package se.lexicon.model;

// A participant who comes on behalf of a company or an organization.
public class Representative extends Participant {


    //--- fields ---
    private String organization;


    //--- constructor ---
    public Representative(String name, String email, String organization){
        super(name, email);
        setOrganization(organization);
    }


    //--- getters ---
    public String getOrganization() {
        return organization;
    }


    //--- setters ---
    // The organization can't be blank. Someone without one is an
    // Individual instead.
    public void setOrganization(String organization) {
        if(organization == null || organization.isBlank()){
            throw new IllegalArgumentException("organization can not be blank");
        }
        this.organization = organization;
    }


    //--- methods ---
    // Name, email and organization, e.g.
    // Ms. Hathaway (hathaway@brightbakery.se) from Bright Bakery.
    @Override
    public String describe(){
        return getName() + " (" + getEmail() + ") from " + getOrganization();
    }

}
