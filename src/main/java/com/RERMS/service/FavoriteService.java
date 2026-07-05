package com.RERMS.service;

import com.RERMS.model.Favorite;
import com.RERMS.model.Property;
import com.RERMS.model.User;
import com.RERMS.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    public boolean toggleFavorite(User user, Property property) {
        Optional<Favorite> existing = favoriteRepository.findByUserAndProperty(user, property);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return false;
        } else {
            Favorite fav = new Favorite();
            fav.setUser(user);
            fav.setProperty(property);
            favoriteRepository.save(fav);
            return true;
        }
    }

    public boolean isFavorite(User user, Property property) {
        if (user == null) return false;
        return favoriteRepository.existsByUserAndProperty(user, property);
    }

    public List<Favorite> getUserFavorites(User user) {
        return favoriteRepository.findByUser(user);
    }

    public long getFavoriteCount(Property property) {
        return favoriteRepository.countByProperty(property);
    }

    public List<Property> getFavoriteProperties(User user) {
        return favoriteRepository.findByUser(user).stream()
                .map(Favorite::getProperty)
                .toList();
    }
}
