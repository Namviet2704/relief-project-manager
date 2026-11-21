package reliefmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class VolunteerTeam implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private String contactPerson;
    private String contactDetails;

    public VolunteerTeam(String name, String contactPerson, String contactDetails) {
        setName(name);
        setContactPerson(contactPerson);
        setContactDetails(contactDetails);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name must not be null or empty");
        }
        this.name = name.trim();
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson == null ? "" : contactPerson.trim();
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails == null ? "" : contactDetails.trim();
    }

    @Override
    public String toString() {
        return name;
    }

}