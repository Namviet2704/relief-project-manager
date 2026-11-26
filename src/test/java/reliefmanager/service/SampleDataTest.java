package reliefmanager.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import reliefmanager.model.Project;
import reliefmanager.model.ReliefData;

class SampleDataTest {

    @Test
    void sampleDataContainsProjectsAndTeams() {
        ReliefData data = SampleData.create();
        assertEquals(5, data.getProjects().size());
        assertEquals(3, data.getTeams().size());
    }

    @Test
    void allPercentagesAreBetween0And100() {
        for (Project p : SampleData.create().getProjects()) {
            double percent = p.getFulfilmentPercent();
            assertTrue(percent >= 0 && percent <= 100, p.getName() + " has invalid percent " + percent);
        }
    }
}