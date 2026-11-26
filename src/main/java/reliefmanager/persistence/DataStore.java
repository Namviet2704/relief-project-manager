package reliefmanager.persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

import reliefmanager.model.ReliefData;

/** Saves and loads all program data to and from a file using Java serialization. */
public class DataStore {

    /** Writes all data to the given file, replacing it if it exists. */
    public void save(ReliefData data, Path file) throws IOException {
        Objects.requireNonNull(data, "Data must not be null");
        Objects.requireNonNull(file, "File must not be null");
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(temp)))) {
            out.writeObject(data);
        }
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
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