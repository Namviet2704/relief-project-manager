package reliefmanager.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import reliefmanager.model.Donation;
import reliefmanager.model.ItemCategory;
import reliefmanager.model.Location;
import reliefmanager.model.Project;
import reliefmanager.model.ReliefData;
import reliefmanager.model.VolunteerTeam;
import reliefmanager.persistence.DataStore;
import reliefmanager.service.ProjectService;
import reliefmanager.view.DonationDialog.DonationInput;
import reliefmanager.view.MainFrame;
import reliefmanager.view.ProjectDialog.ProjectInput;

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

    /** A marker was clicked: select the project in the table and show its details. */
    public void projectClickedOnMap(Project project) {
        view.selectProject(project);
        view.showProjectDetails(project);
    }

        /** An empty spot on the map was clicked: create a new project at that location. */
    public void emptySpotClickedOnMap(double latitude, double longitude) {
        createProject(latitude, longitude);
    }

    // ---------- Projects ----------

    public void newProject() {
        createProject(null, null);
    }

    private void createProject(Double latitude, Double longitude) {
        Optional<ProjectInput> input = view.showNewProjectDialog(latitude, longitude);
        if (input.isEmpty() || !confirmLocation(input.get().location())) {
            return;
        }
        ProjectInput in = input.get();
        Project project = new Project(in.name(), in.description(), in.location(),
                in.disasterType(), in.urgency());
        service.addProject(project);
        markChanged();
        view.selectProject(project);
        view.setStatus("Added project \"" + project.getName() + "\"");
    }

    public void editProject() {
        Optional<Project> selected = selectedProjectOrWarn();
        if (selected.isEmpty()) {
            return;
        }
        Project project = selected.get();
        Optional<ProjectInput> input = view.showEditProjectDialog(project);
        if (input.isEmpty() || !confirmLocation(input.get().location())) {
            return;
        }
        ProjectInput in = input.get();
        project.setName(in.name());
        project.setDescription(in.description());
        project.setLocation(in.location());
        project.setDisasterType(in.disasterType());
        project.setUrgency(in.urgency());
        markChanged();
        view.selectProject(project);
        view.setStatus("Updated project \"" + project.getName() + "\"");
    }

    public void deleteProject() {
        Optional<Project> selected = selectedProjectOrWarn();
        if (selected.isEmpty()) {
            return;
        }
        Project project = selected.get();
        String message = String.format(
                "Delete \"%s\"?%nIts %d item needs and %d donations will also be deleted.",
                project.getName(), project.getNeeds().size(), project.getDonations().size());
        if (!view.confirm(message)) {
            return;
        }
        service.removeProject(project);
        markChanged();
        view.setStatus("Deleted project \"" + project.getName() + "\"");
    }

    /** The selected project, or a hint to select one first. */
    private Optional<Project> selectedProjectOrWarn() {
        Optional<Project> selected = view.getSelectedProject();
        if (selected.isEmpty()) {
            view.showInfo("Please select a project in the table or on the map first.");
        }
        return selected;
    }

    /** Warns if the location is outside the map. Returns true if it is OK to save. */
    private boolean confirmLocation(Location location) {
        if (view.isOnMap(location.latitude(), location.longitude())) {
            return true;
        }
        return view.confirm("This location is outside the map area, so the project will not appear on the map.\n"
                + "Do you want to save it anyway?");
    }

        // ---------- Item needs ----------

    public void openItemNeeds() {
        Optional<Project> selected = selectedProjectOrWarn();
        if (selected.isEmpty()) {
            return;
        }
        Project project = selected.get();
        view.showNeedsDialog(project);
        view.selectProject(project);   // keep the project selected after the dialog closes
    }

    /** Called by the needs dialog. Throws IllegalArgumentException with a readable message if the input is invalid. */
    public void addCategory(Project project, String name, String unit, int requiredQuantity) {
        project.addCategory(new ItemCategory(name, unit), requiredQuantity);
        markChanged();
    }

    public void changeRequiredQuantity(Project project, ItemCategory category, int requiredQuantity) {
        project.setRequiredQuantity(category, requiredQuantity);
        markChanged();
    }

    public void removeCategory(Project project, ItemCategory category) {
        project.removeCategory(category);
        markChanged();
    }

    // ---------- Donations ----------

    public void recordDonation() {
        Optional<Project> selected = selectedProjectOrWarn();
        if (selected.isEmpty()) {
            return;
        }
        Project project = selected.get();
        if (project.getCategories().isEmpty()) {
            view.showInfo("This project has no item categories yet.\n"
                    + "Add them first with Project → Item needs.");
            return;
        }
        if (service.getTeams().isEmpty()) {
            view.showInfo("There are no volunteer teams yet.\n"
                    + "Add one first with Teams → Manage teams.");
            return;
        }
        Optional<DonationInput> input = view.showDonationDialog(project, service.getTeams());
        if (input.isEmpty()) {
            return;
        }
        DonationInput in = input.get();
        service.recordDonation(project, new Donation(in.team(), in.category(), in.quantity(), in.date()));
        markChanged();
        view.selectProject(project);
        view.setStatus(String.format("Recorded %d %s of %s from %s",
                in.quantity(), in.category().getUnit(), in.category().getName(), in.team().getName()));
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

        // ---------- Views ----------

    public void showProjectDetails() {
        selectedProjectOrWarn().ifPresent(view::showProjectDetails);
    }

    public void openPriorityList() {
        view.showPriorityDialog();
    }

    // ---------- Volunteer teams ----------

    public void openTeams() {
        view.showTeamsDialog();
    }

    /** Called by the teams dialog. Throws IllegalArgumentException if the name is empty or already used. */
    public void addTeam(String name, String contactPerson, String contactDetails) {
        service.addTeam(new VolunteerTeam(name, contactPerson, contactDetails));
        markChanged();
    }

    public void updateTeam(VolunteerTeam team, String name, String contactPerson, String contactDetails) {
        service.updateTeam(team, name, contactPerson, contactDetails);
        markChanged();
    }

    /** Throws IllegalStateException if the team has recorded donations. */
    public void removeTeam(VolunteerTeam team) {
        service.removeTeam(team);
        markChanged();
    }
}