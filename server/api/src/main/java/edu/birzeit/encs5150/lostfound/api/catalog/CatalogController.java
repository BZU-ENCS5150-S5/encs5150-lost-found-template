package edu.birzeit.encs5150.lostfound.api.catalog;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CategoryRepository categories;
    private final LocationRepository locations;

    public CatalogController(CategoryRepository categories, LocationRepository locations) {
        this.categories = categories;
        this.locations = locations;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return categories.findByActiveTrueOrderByName();
    }

    @GetMapping("/locations")
    public List<Location> locations() {
        return locations.findByActiveTrueOrderByName();
    }
}
