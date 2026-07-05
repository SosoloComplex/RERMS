package com.RERMS.repository;

import com.RERMS.model.Property;
import com.RERMS.model.Type;
import com.RERMS.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByUser(User user);
    List<Property> findByPriceBetween(Double minPrice, Double maxPrice);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.propertyImage WHERE p.available = true")
    List<Property> findByAvailableTrue();

    List<Property> findByAvailableTrueAndType(Type type);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.propertyImage JOIN p.location l WHERE p.available = true AND l.region = :region")
    List<Property> findByAvailableTrueAndLocationRegion(@Param("region") String region);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.propertyImage JOIN p.location l WHERE p.available = true AND l.district = :district")
    List<Property> findByAvailableTrueAndLocationDistrict(@Param("district") String district);

    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.propertyImage WHERE p.available = true AND p.price BETWEEN :min AND :max")
    List<Property> findByAvailableTrueAndPriceBetween(@Param("min") Double min, @Param("max") Double max);
}

