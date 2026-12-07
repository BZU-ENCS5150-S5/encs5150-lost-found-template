package edu.birzeit.encs5150.lostfound.api.catalog;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByActiveTrueOrderByName();
}
