package reliefmanager.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

import reliefmanager.model.Project;
import reliefmanager.model.ReliefData;
import reliefmanager.persistence.DataStore;
import reliefmanager.service.ProjectService;
import reliefmanager.view.MainFrame;

/** Handles the user's actions from the main window and connects the view with the services. */
public class MainController {

    private static final String EXTENSION = ".relief";

    private final ProjectService service;
    private final DataStore store;
    private MainFrame view;

    /** The file the data was last opened from or saved to; null if not saved yet. */
    private Path currentFile;
    /** True if the data changed since it was last saved. */
    private boolean unsavedChanges;

    public MainController(ProjectService service, DataStore store) {
        this.service = service;
        this.store = store;
    }

    public void setView(MainFrame view) {
        this.view = view;
        updateTitle();
    }

    /** Called after every change to the data: marks it unsaved and refreshes the window. */
    public void markChanged() {
        unsavedChanges = true;
        updateTitle();
        view.refresh();
    }

    // ---------- File menu ----------

    public void newFile() {
        if (!confirmDiscardChanges()) {
            return;
        }
        service.setData(new ReliefData());
        currentFile = null;
        unsavedChanges = false;
        view.refresh();
        updateTitle();
    }

    public void openFile() {
        if (!confirmDiscardChanges()) {
            return;
        }
        Optional<Path> chosen = view.chooseFileToOpen();
        if (chosen.isEmpty()) {
            return;                                  // user cancelled
        }
        Path file = chosen.get();
        try {
            service.setData(store.load(file));
            currentFile = file;
            unsavedChanges = false;
            view.refresh();
            updateTitle();
            view.setStatus("Opened " + file.getFileName());
        } catch (IOException e) {
            view.showError("Could not open the file.\n" + e.getMessage());
        }
    }

    /** Saves to the current file, or asks for a file name if there is none. Returns true if saved. */
    public boolean saveFile() {
        if (currentFile == null) {
            return saveFileAs();
        }
        return writeTo(currentFile);
    }

    /** Asks for a file name and saves there. Returns true if saved. */
    public boolean saveFileAs() {
        Optional<Path> chosen = view.chooseFileToSave();
        if (chosen.isEmpty()) {
            return false;                            // user cancelled
        }
        return writeTo(withExtension(chosen.get()));
    }

    public void exit() {
        if (confirmDiscardChanges()) {
            view.dispose();
        }
    }

    // ---------- Map ----------

    /** A marker was clicked: select the project in the table. */
    public void projectClickedOnMap(Project project) {
        view.selectProject(project);
    }

    /** An empty spot was clicked. For now, show the coordinates; step 10 opens the new project form here. */
    public void emptySpotClickedOnMap(double latitude, double longitude) {
        view.setStatus(String.format(Locale.ROOT, "Clicked at latitude %.4f, longitude %.4f", latitude, longitude));
    }

    // ---------- Helpers ----------

    private boolean writeTo(Path file) {
        try {
            store.save(service.getData(), file);
            currentFile = file;
            unsavedChanges = false;
            updateTitle();
            view.setStatus("Saved to " + file.getFileName());
            return true;
        } catch (IOException e) {
            view.showError("Could not save the file.\n" + e.getMessage());
            return false;
        }
    }

    /**
     * If there are unsaved changes, asks the user whether to save them.
     * Returns true if it is OK to continue (saved or discarded), false if the user cancelled.
     */
    private boolean confirmDiscardChanges() {
        if (!unsavedChanges) {
            return true;
        }
        return switch (view.askSaveChanges()) {
            case SAVE -> saveFile();
            case DISCARD -> true;
            case CANCEL -> false;
        };
    }

    /** Shows the file name in the window title, with a * if there are unsaved changes. */
    private void updateTitle() {
        String name = currentFile == null ? "Untitled" : currentFile.getFileName().toString();
        view.setTitle((unsavedChanges ? "*" : "") + name + " – Relief Project Manager");
    }

    private static Path withExtension(Path file) {
        String name = file.getFileName().toString();
        return name.toLowerCase().endsWith(EXTENSION) ? file : file.resolveSibling(name + EXTENSION);
    }
}