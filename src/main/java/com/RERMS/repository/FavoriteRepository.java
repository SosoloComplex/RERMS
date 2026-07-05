package com.RERMS.repository;

import com.RERMS.model.Favorite;
import com.RERMS.model.User;
import com.RERMS.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(User user);
    Optional<Favorite> findByUserAndProperty(User user, Property property);
    boolean existsByUserAndProperty(User user, Property property);
    long countByProperty(Property property);
}
