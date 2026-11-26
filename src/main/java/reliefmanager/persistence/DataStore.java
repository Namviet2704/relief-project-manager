package reliefmanager.persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import reliefmanager.model.ReliefData;

/** Saves and loads all program data to and from a file using Java serialization. */
public class DataStore {

    /** Writes all data to the given file, replacing it if it exists. */
    public void save(ReliefData data, Path file) throws IOException {
        Objects.requireNonNull(data, "Data must not be null");
        Objects.requireNonNull(file, "File must not be null");
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeObject(data);
        }
    }

    /**
     * Reads all data from the given file.
     *
     * @throws IOException if the file does not exist, is damaged or is not a data file of this program
     */
    public ReliefData load(Path file) throws IOException {
        Objects.requireNonNull(file, "File must not be null");
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            Object obj = in.readObject();
            if (obj instanceof ReliefData data) {
                return data;
            }
            throw new IOException("The file is not a Relief Project Manager data file.");
        } catch (ClassNotFoundException | InvalidClassException e) {
            throw new IOException("The file was created by an incompatible version of the program.", e);
        }
    }
}