package reliefmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ReliefData implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<Project> projects = new ArrayList<>();
    private final List<VolunteerTeam> teams = new ArrayList<>();

    public List<Project> getProjects() {
        return projects;
    }

    public List<VolunteerTeam> getTeams() {
        return teams;
    }
}