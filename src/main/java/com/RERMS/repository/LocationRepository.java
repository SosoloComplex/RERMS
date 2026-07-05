package com.RERMS.repository;

import com.RERMS.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    @Query("SELECT DISTINCT l.region FROM Location l WHERE l.region IS NOT NULL")
    List<String> findDistinctRegions();

    @Query("SELECT DISTINCT l.district FROM Location l WHERE l.district IS NOT NULL")
    List<String> findDistinctDistricts();

    @Query("SELECT DISTINCT l.district FROM Location l WHERE l.region = :region")
    List<String> findDistrictsByRegion(String region);
}
