package com.RERMS.service;

import com.RERMS.model.Property;
import com.RERMS.model.Type;
import com.RERMS.model.User;
import com.RERMS.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    public Property createProperty(Property property) {
        return propertyRepository.save(property);
    }

    public Optional<Property> findById(Long id) {
        return propertyRepository.findById(id);
    }

    public List<Property> findByUser(User user) {
        return propertyRepository.findByUser(user);
    }

    public List<Property> findAvailableProperties() {
        return propertyRepository.findByAvailableTrue();
    }

    public List<Property> findPropertiesByPriceRange(Double minPrice, Double maxPrice) {
        return propertyRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public List<Property> findAvailableByType(Type type) {
        return propertyRepository.findByAvailableTrueAndType(type);
    }

    public List<Property> findAvailableByRegion(String region) {
        return propertyRepository.findByAvailableTrueAndLocationRegion(region);
    }

    public List<Property> findAvailableByDistrict(String district) {
        return propertyRepository.findByAvailableTrueAndLocationDistrict(district);
    }

    public List<Property> findAvailableByPriceRange(Double min, Double max) {
        return propertyRepository.findByAvailableTrueAndPriceBetween(min, max);
    }

    public List<Property> getAllProperties() {
        return propertyRepository.findAll();
    }

    public Property updateProperty(Property property) {
        return propertyRepository.save(property);
    }

    public void deleteProperty(Long id) {
        propertyRepository.deleteById(id);
    }

    public void markAsAvailable(Long propertyId) {
        Optional<Property> property = propertyRepository.findById(propertyId);
        if (property.isPresent()) {
            property.get().setAvailable(true);
            propertyRepository.save(property.get());
        }
    }

    public void markAsUnavailable(Long propertyId) {
        Optional<Property> property = propertyRepository.findById(propertyId);
        if (property.isPresent()) {
            property.get().setAvailable(false);
            propertyRepository.save(property.get());
        }
    }
}

