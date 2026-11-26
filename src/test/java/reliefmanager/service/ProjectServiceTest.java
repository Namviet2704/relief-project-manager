package reliefmanager.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import reliefmanager.model.*;

class ProjectServiceTest {

    private ProjectService service;
    private VolunteerTeam team;

    @BeforeEach
    void setUp() {
        service = new ProjectService(new ReliefData());
        team = new VolunteerTeam("BME Volunteers", "", "");
        service.addTeam(team);
    }

    /** Creates a project needing 100 bottles of water, of which {@code received} have arrived. */
    private Project project(String name, DisasterType type, Urgency urgency, String place, int received) {
        Project p = new Project(name, "", new Location(place, 47.5, 19.0), type, urgency);
        ItemCategory water = new ItemCategory("Water", "bottles");
        p.addCategory(water, 100);
        if (received > 0) {
            p.recordDonation(new Donation(team, water, received, LocalDate.of(2026, 11, 20)));
        }
        service.addProject(p);
        return p;
    }

    @Test
    void higherUrgencyComesFirst() {
        Project low = project("Low", DisasterType.FLOOD, Urgency.LOW, "Budapest", 0);
        Project critical = project("Critical", DisasterType.FLOOD, Urgency.CRITICAL, "Budapest", 90);
        assertEquals(List.of(critical, low), service.getPriorityList());
    }

    @Test
    void sameUrgencyLowerPercentComesFirst() {
        Project half = project("Half", DisasterType.FLOOD, Urgency.HIGH, "Budapest", 50);
        Project almostEmpty = project("Almost empty", DisasterType.FLOOD, Urgency.HIGH, "Budapest", 10);
        assertEquals(List.of(almostEmpty, half), service.getPriorityList());
    }

    @Test
    void filterByDisasterType() {
        project("Flood", DisasterType.FLOOD, Urgency.HIGH, "Budapest", 0);
        Project fire = project("Fire", DisasterType.FIRE, Urgency.HIGH, "Budapest", 0);
        assertEquals(List.of(fire), service.filter(DisasterType.FIRE, null));
    }

    @Test
    void filterByPlaceIgnoresCase() {
        Project city = project("City", DisasterType.POVERTY, Urgency.MEDIUM, "District VIII, Budapest", 0);
        project("Town", DisasterType.FLOOD, Urgency.HIGH, "Szentendre", 0);
        assertEquals(List.of(city), service.filter(null, "budapest"));
    }

    @Test
    void emptyFilterReturnsAllProjects() {
        project("A", DisasterType.FLOOD, Urgency.HIGH, "Budapest", 0);
        project("B", DisasterType.FIRE, Urgency.LOW, "Szentendre", 0);
        assertEquals(2, service.filter(null, "   ").size());
    }

    @Test
    void duplicateTeamNameIsRejected() {
        VolunteerTeam sameName = new VolunteerTeam("bme volunteers", "", "");
        assertThrows(IllegalArgumentException.class, () -> service.addTeam(sameName));
    }

    @Test
    void teamWithDonationsCannotBeRemoved() {
        project("A", DisasterType.FLOOD, Urgency.HIGH, "Budapest", 30);
        assertThrows(IllegalStateException.class, () -> service.removeTeam(team));
        assertTrue(service.getTeams().contains(team));
    }

    @Test
    void teamWithoutDonationsCanBeRemoved() {
        service.removeTeam(team);
        assertTrue(service.getTeams().isEmpty());
    }

    @Test
    void contributionsAreGroupedByProjectAndTotalled() {
        project("A", DisasterType.FLOOD, Urgency.HIGH, "Budapest", 30);
        project("B", DisasterType.FIRE, Urgency.LOW, "Szentendre", 20);

        Map<Project, List<Donation>> contributions = service.getContributions(team);
        assertEquals(2, contributions.size());

        Map<ItemCategory, Integer> totals = service.getTotalsByCategory(team);
        assertEquals(50, totals.get(new ItemCategory("Water", "bottles")));
    }
}