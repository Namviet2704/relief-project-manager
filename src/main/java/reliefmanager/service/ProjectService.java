package reliefmanager.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import reliefmanager.model.DisasterType;
import reliefmanager.model.Donation;
import reliefmanager.model.ItemCategory;
import reliefmanager.model.Project;
import reliefmanager.model.ReliefData;
import reliefmanager.model.VolunteerTeam;

/** Business logic on top of the program's data: priority list, filtering, teams and contributions. */
public class ProjectService {

    /** Higher urgency first; for the same urgency, lower fulfilment first; then by name. */
    public static final Comparator<Project> PRIORITY_ORDER =
            Comparator.comparing(Project::getUrgency, Comparator.reverseOrder())
                      .thenComparingDouble(Project::getFulfilmentPercent)
                      .thenComparing(Project::getName, String.CASE_INSENSITIVE_ORDER);

    private ReliefData data;

    public ProjectService(ReliefData data) {
        setData(data);
    }

    public ReliefData getData() {
        return data;
    }

    /** Replaces all data, e.g. after loading a file. */
    public void setData(ReliefData data) {
        this.data = Objects.requireNonNull(data, "Data must not be null");
    }

    // ---------- Projects ----------

    public List<Project> getProjects() {
        return Collections.unmodifiableList(data.getProjects());
    }

    public void addProject(Project project) {
        data.getProjects().add(Objects.requireNonNull(project, "Project must not be null"));
    }

    public void removeProject(Project project) {
        data.getProjects().remove(project);
    }

    /** All projects in priority order. */
    public List<Project> getPriorityList() {
        return data.getProjects().stream().sorted(PRIORITY_ORDER).toList();
    }

    /**
     * Projects matching the filter, in priority order.
     *
     * @param type      only this disaster type, or null for all types
     * @param placeText part of the place name (ignoring case), or null/empty for all places
     */
    public List<Project> filter(DisasterType type, String placeText) {
        String text = placeText == null ? "" : placeText.trim().toLowerCase(Locale.ROOT);
        return data.getProjects().stream()
                .filter(p -> type == null || p.getDisasterType() == type)
                .filter(p -> text.isEmpty()
                        || p.getLocation().placeName().toLowerCase(Locale.ROOT).contains(text))
                .sorted(PRIORITY_ORDER)
                .toList();
    }

    // ---------- Volunteer teams ----------

    public List<VolunteerTeam> getTeams() {
        return Collections.unmodifiableList(data.getTeams());
    }

    /** True if another team (not {@code except}) already uses this name, ignoring case. */
    public boolean isTeamNameTaken(String name, VolunteerTeam except) {
        return data.getTeams().stream()
                .anyMatch(t -> t != except && t.getName().equalsIgnoreCase(name.trim()));
    }

    public void addTeam(VolunteerTeam team) {
        Objects.requireNonNull(team, "Team must not be null");
        if (isTeamNameTaken(team.getName(), null)) {
            throw new IllegalArgumentException("A team with this name already exists: " + team.getName());
        }
        data.getTeams().add(team);
    }

    /** Removes a team. Teams that have donated cannot be removed, so the donation history stays complete. */
    public void removeTeam(VolunteerTeam team) {
        boolean hasDonations = data.getProjects().stream().anyMatch(p -> p.hasDonationsFrom(team));
        if (hasDonations) {
            throw new IllegalStateException("Team has recorded donations and cannot be deleted: " + team.getName());
        }
        data.getTeams().remove(team);
    }

        /** Changes a team's data. The new name must not be used by another team. */
    public void updateTeam(VolunteerTeam team, String name, String contactPerson, String contactDetails) {
        Objects.requireNonNull(team, "Team must not be null");
        Objects.requireNonNull(name, "Name must not be null");
        if (isTeamNameTaken(name, team)) {
            throw new IllegalArgumentException("A team with this name already exists: " + name.trim());
        }
        team.setName(name);
        team.setContactPerson(contactPerson);
        team.setContactDetails(contactDetails);
    }

    /** Records a donation, checking that both the project and the team belong to this data. */
    public void recordDonation(Project project, Donation donation) {
        if (!data.getProjects().contains(project)) {
            throw new IllegalArgumentException("Unknown project: " + project);
        }
        if (!data.getTeams().contains(donation.getTeam())) {
            throw new IllegalArgumentException("Unknown volunteer team: " + donation.getTeam());
        }
        project.recordDonation(donation);
    }

    /** All donations of a team, grouped by project. */
    public Map<Project, List<Donation>> getContributions(VolunteerTeam team) {
        Map<Project, List<Donation>> result = new LinkedHashMap<>();
        for (Project project : data.getProjects()) {
            List<Donation> fromTeam = project.getDonations().stream()
                    .filter(d -> d.getTeam() == team)
                    .toList();
            if (!fromTeam.isEmpty()) {
                result.put(project, fromTeam);
            }
        }
        return result;
    }

    /** Total quantity a team has donated per item category, across all projects. */
    public Map<String, Integer> getTotalsByCategory(VolunteerTeam team) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        getContributions(team).values().forEach(list ->
                list.forEach(d -> totals.merge(d.getCategory().toString(), d.getQuantity(), Integer::sum)));
        return totals;
    }
}