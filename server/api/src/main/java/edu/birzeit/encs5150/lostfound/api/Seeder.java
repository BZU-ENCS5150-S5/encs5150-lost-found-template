package edu.birzeit.encs5150.lostfound.api;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import edu.birzeit.encs5150.lostfound.api.catalog.Category;
import edu.birzeit.encs5150.lostfound.api.catalog.CategoryRepository;
import edu.birzeit.encs5150.lostfound.api.catalog.Location;
import edu.birzeit.encs5150.lostfound.api.catalog.LocationRepository;
import edu.birzeit.encs5150.lostfound.api.report.Report;
import edu.birzeit.encs5150.lostfound.api.report.ReportRepository;

/**
 * Fills an empty database with the same starting data for every team.
 * All people in here are made up. To start over: docker compose down -v
 */
@Component
public class Seeder implements CommandLineRunner {

    private final CategoryRepository categories;
    private final LocationRepository locations;
    private final ReportRepository reports;

    public Seeder(CategoryRepository categories, LocationRepository locations, ReportRepository reports) {
        this.categories = categories;
        this.locations = locations;
        this.reports = reports;
    }

    @Override
    public void run(String... args) {
        if (categories.count() > 0) {
            return;
        }
        for (String name : new String[] {"ID Cards", "Keys", "Wallets", "Phones", "Laptops & Tablets",
                "USB Drives", "Headphones", "Books & Notes", "Bags", "Clothing", "Other"}) {
            categories.save(new Category(name));
        }
        locations.save(new Location("Engineering Building", "Labs, lecture halls and the ground-floor corridor"));
        locations.save(new Location("Main Library", "Reading halls, study rooms and the entrance desk"));
        locations.save(new Location("Science Building", "Lecture halls and labs"));
        locations.save(new Location("Student Cafeteria", "Seating area and counters"));
        locations.save(new Location("Sports Complex", "Gym, courts and changing rooms"));
        locations.save(new Location("Shuttle Stop", "Main gate bus and shuttle stop"));
        locations.save(new Location("Parking Area", "Student parking lots"));

        sample(Report.Type.FOUND, "Black wallet", "Found on a table near the counters.", 3L, 4L, 2, "1229001",
                Report.Status.ACTIVE);
        sample(Report.Type.FOUND, "Student ID card", "Found in study room 2. Hand in to verify.", 1L, 2L, 1,
                "1229002", Report.Status.ACTIVE);
        sample(Report.Type.LOST, "Grey wireless earbuds", "Lost after the morning lecture, white case.", 7L, 1L, 3,
                "1229003", Report.Status.ACTIVE);
        sample(Report.Type.LOST, "Car keys with a red tag", "Lost between the parking and the library.", 2L, 7L, 0,
                "1229004", Report.Status.PENDING);
        sample(Report.Type.FOUND, "Blue USB drive 32 GB", "Left in a lab PC.", 6L, 1L, 5, "1229005",
                Report.Status.RESOLVED);
    }

    private void sample(Report.Type type, String title, String description, Long categoryId, Long locationId,
                        int daysAgo, String owner, Report.Status status) {
        Report report = new Report(UUID.randomUUID().toString(), type, title, description, categoryId, locationId,
                LocalDate.now().minusDays(daysAgo), owner);
        report.setStatus(status);
        reports.save(report);
    }
}
