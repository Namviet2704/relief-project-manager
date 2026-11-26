package reliefmanager.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import reliefmanager.model.Project;
import reliefmanager.model.ReliefData;
import reliefmanager.model.VolunteerTeam;
import reliefmanager.service.SampleData;

class DataStoreTest {

    @TempDir
    Path tempDir;

    private final DataStore store = new DataStore();

    @Test
    void savedDataCanBeLoadedAgain() throws IOException {
        ReliefData original = SampleData.create();
        Path file = tempDir.resolve("data.dat");

        store.save(original, file);
        ReliefData loaded = store.load(file);

        assertEquals(original.getProjects().size(), loaded.getProjects().size());
        assertEquals(original.getTeams().size(), loaded.getTeams().size());
        for (int i = 0; i < original.getProjects().size(); i++) {
            Project a = original.getProjects().get(i);
            Project b = loaded.getProjects().get(i);
            assertEquals(a.getName(), b.getName());
            assertEquals(a.getFulfilmentPercent(), b.getFulfilmentPercent(), 0.001);
            assertEquals(a.getDonations().size(), b.getDonations().size());
        }
    }

    @Test
    void teamsStayTheSameObjectsAfterLoading() throws IOException {
        Path file = tempDir.resolve("data.dat");
        store.save(SampleData.create(), file);
        ReliefData loaded = store.load(file);

        VolunteerTeam teamInList = loaded.getTeams().get(0);
        boolean donatedSomewhere = loaded.getProjects().stream()
                .anyMatch(p -> p.hasDonationsFrom(teamInList));
        assertTrue(donatedSomewhere, "Donations must refer to the same team objects as the team list");
    }

    @Test
    void missingFileThrowsIOException() {
        Path missing = tempDir.resolve("does-not-exist.dat");
        assertThrows(IOException.class, () -> store.load(missing));
    }

    @Test
    void damagedFileThrowsIOException() throws IOException {
        Path file = tempDir.resolve("damaged.dat");
        Files.writeString(file, "this is not a serialized object");
        assertThrows(IOException.class, () -> store.load(file));
    }

    @Test
    void fileWithOtherObjectThrowsIOException() throws IOException {
        Path file = tempDir.resolve("other.dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("just a string");
        }
        assertThrows(IOException.class, () -> store.load(file));
    }
}