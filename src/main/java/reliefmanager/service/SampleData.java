package reliefmanager.service;

import java.time.LocalDate;

import reliefmanager.model.*;

/** Creates sample data for demonstration. All names and cases are fictional. */
public final class SampleData {

    private SampleData() {
    }

    public static ReliefData create() {
        ReliefData data = new ReliefData();

        VolunteerTeam bme = new VolunteerTeam("BME Volunteers", "Anna Kiss", "anna.kiss@example.com");
        VolunteerTeam helpers = new VolunteerTeam("Danube Helpers", "Péter Nagy", "+36 30 123 4567");
        VolunteerTeam students = new VolunteerTeam("International Students Club", "Linh Tran", "isc@example.com");
        data.getTeams().add(bme);
        data.getTeams().add(helpers);
        data.getTeams().add(students);

        // 1. Flood near the Danube
        Project flood = new Project("Flood relief in Budafok",
                "Houses near the river were flooded after heavy rain.",
                new Location("Budafok, District XXII", 47.4310, 19.0400),
                DisasterType.FLOOD, Urgency.CRITICAL);
        ItemCategory water = new ItemCategory("Drinking water", "bottles");
        ItemCategory sandbags = new ItemCategory("Sandbags", "pieces");
        ItemCategory blankets = new ItemCategory("Blankets", "pieces");
        flood.addCategory(water, 500);
        flood.addCategory(sandbags, 1000);
        flood.addCategory(blankets, 150);
        flood.recordDonation(new Donation(helpers, water, 120, LocalDate.of(2026, 11, 18)));
        flood.recordDonation(new Donation(bme, sandbags, 200, LocalDate.of(2026, 11, 19)));
        data.getProjects().add(flood);

        // 2. Winter help for families
        Project winter = new Project("Winter help for families",
                "Families with small children need warm clothes and food for the winter.",
                new Location("District VIII, Budapest", 47.4895, 19.0820),
                DisasterType.POVERTY, Urgency.HIGH);
        ItemCategory jackets = new ItemCategory("Winter jackets", "pieces");
        ItemCategory food = new ItemCategory("Food packages", "packages");
        ItemCategory cash = new ItemCategory("Cash", "HUF");
        winter.addCategory(jackets, 80);
        winter.addCategory(food, 200);
        winter.addCategory(cash, 300000);
        winter.recordDonation(new Donation(students, jackets, 45, LocalDate.of(2026, 11, 15)));
        winter.recordDonation(new Donation(bme, food, 120, LocalDate.of(2026, 11, 20)));
        winter.recordDonation(new Donation(helpers, cash, 120000, LocalDate.of(2026, 11, 21)));
        data.getProjects().add(winter);

        // 3. Apartment fire
        Project fire = new Project("Apartment fire in Kőbánya",
                "Residents of a burned building need basic household items.",
                new Location("Kőbánya, District X", 47.4800, 19.1400),
                DisasterType.FIRE, Urgency.HIGH);
        ItemCategory hygiene = new ItemCategory("Hygiene kits", "kits");
        ItemCategory bedding = new ItemCategory("Bedding sets", "sets");
        fire.addCategory(hygiene, 60);
        fire.addCategory(bedding, 40);
        fire.recordDonation(new Donation(students, hygiene, 60, LocalDate.of(2026, 11, 12)));
        fire.recordDonation(new Donation(bme, bedding, 30, LocalDate.of(2026, 11, 14)));
        data.getProjects().add(fire);

        // 4. Storm damage
        Project storm = new Project("Storm damage in Óbuda",
                "Roofs and windows were damaged by a strong storm.",
                new Location("Óbuda, District III", 47.5420, 19.0450),
                DisasterType.STORM, Urgency.MEDIUM);
        ItemCategory tarps = new ItemCategory("Tarpaulins", "pieces");
        storm.addCategory(tarps, 100);
        storm.recordDonation(new Donation(helpers, tarps, 85, LocalDate.of(2026, 11, 10)));
        data.getProjects().add(storm);

        // 5. School supplies (no donations yet)
        Project school = new Project("School supplies for children",
                "Children from low-income families need school supplies.",
                new Location("Újpest, District IV", 47.5600, 19.0900),
                DisasterType.POVERTY, Urgency.LOW);
        school.addCategory(new ItemCategory("School bags", "pieces"), 50);
        school.addCategory(new ItemCategory("Notebooks", "pieces"), 300);
        data.getProjects().add(school);

        return data;
    }
}