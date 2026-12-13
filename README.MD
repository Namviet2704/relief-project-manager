# Relief Project Manager

A Java Swing desktop application for coordinating local relief projects in Budapest. It tracks:

- what each project needs;
- which volunteer teams donated what;
- how close each project is to being fully supplied.

All projects are also shown as coloured markers on a map of the city.

Built as the homework for **Programming 3** at the Budapest University of Technology and Economics (BME VIK).

<!-- Add a screenshot: save it as docs/screenshot.png and uncomment the next line -->
<!-- ![Main window](docs/screenshot.png) -->

## Features

- **Projects:** create, edit and delete relief projects. Each project has a disaster type, an urgency level and a location.
- **Item needs:** every project has its own item categories (for example *Drinking water: 500 bottles*). Each category records the required and the received quantity.
- **Donations:** record which volunteer team donated how much of which item. The fulfilment percentage updates automatically.
- **Volunteer teams:** add, edit and delete teams, and view each team's contributions per project and per item.
- **Interactive map:** projects appear as markers on a map of Budapest.
  - Colour shows fulfilment: 🔴 below 40 %, 🟡 40–79 %, 🟢 80 % and above.
  - Size shows urgency.
  - Click a marker to open the project details.
  - Click an empty spot to create a new project at that location.
- **Priority list:** projects are ranked by urgency first, then by lowest fulfilment. The list can be filtered by disaster type or place name.
- **Project details:** a tree view of a project with its needs and donations.
- **Sortable table:** click any column header of the main table to sort by it.
- **Save and open:** all data is saved to a `.relief` file using Java serialization. The window title shows `*` when there are unsaved changes.

The app starts with sample data, so everything can be tried right away. There is no login: the *Coordinator* and *Volunteer* roles in the documentation describe who typically uses each feature.

## Tech stack

| | |
|---|---|
| Language | Java 21 |
| GUI | Swing: `JFrame`, menu bar, `JTable`, `JTree`, `JComboBox`, custom `Graphics2D` painting |
| Data | Collections framework (`List`, `LinkedHashMap`, `Comparator`, streams) |
| Persistence | Java serialization (`ObjectOutputStream` / `ObjectInputStream`) |
| Tests | JUnit 5 (50 tests) |
| Build | Maven |

## Getting started

### Requirements
- JDK 21 or newer
- Maven 3.8 or newer (optional; any Java IDE can run the project too)

### Run with Maven
```bash
git clone https://github.com/<your-username>/relief-project-manager.git
cd relief-project-manager
mvn package
java -jar target/relief-project-manager-0.1.0.jar
```

### Run from an IDE
Open the folder in VS Code (with the *Extension Pack for Java*), IntelliJ IDEA or Eclipse, then run `src/main/java/reliefmanager/App.java`.

### Run the tests
```bash
mvn test
```

## Project structure

The code follows a simple **Model–View–Controller** layout:

```
src/main/java/reliefmanager/
├── App.java              entry point
├── model/                domain classes: Project, Need, Donation, VolunteerTeam, ...
├── service/              business logic: ProjectService, MapProjection, SampleData, ...
├── persistence/          DataStore (save and load with serialization)
├── controller/           MainController (handles user actions)
└── view/                 Swing windows and dialogs, MapPanel, table model
src/main/resources/
└── budapest.png          static map image
src/test/java/reliefmanager/
└── model/ service/ persistence/   JUnit tests
docs/
└── Documentation.pdf     specification, UML diagrams and test description
```

- **Reading data:** views read directly from `ProjectService`.
- **Changing data:** every change goes through `MainController`, which updates the model and refreshes the views.

## Documentation

[`docs/Documentation.pdf`](docs/Documentation.pdf) contains:

- the full specification and use cases;
- class diagrams;
- sequence diagrams for every use case and for the key functions;
- a description of the unit tests.

## Acknowledgements

Map data © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors, available under the Open Database License.
