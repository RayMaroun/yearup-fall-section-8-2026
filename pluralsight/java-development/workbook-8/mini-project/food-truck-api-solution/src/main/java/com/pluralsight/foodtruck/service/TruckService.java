package com.pluralsight.foodtruck.service;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.models.Truck;
import com.pluralsight.foodtruck.repository.MenuItemRepository;
import com.pluralsight.foodtruck.repository.TruckRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

// The work on trucks: reading, searching, saving. The controller only handles requests.
@Service
public class TruckService {
    private final TruckRepository truckRepository;
    private final MenuItemRepository menuItemRepository;

    // Spring hands over both repositories when it creates the service
    public TruckService(TruckRepository truckRepository, MenuItemRepository menuItemRepository) {
        this.truckRepository = truckRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public List<Truck> getAll() {
        return truckRepository.findAll();
    }

    // Ticket 3: search by city and by food type.
    // Each filter is skipped when its value is null, so no filter returns every truck
    public List<Truck> search(String city, String foodType) {
        List<Truck> trucks = truckRepository.findAll();

        return trucks.stream()
                .filter(truck -> city == null || truck.getCity().equalsIgnoreCase(city))
                .filter(truck -> foodType == null || truck.getFoodType().equalsIgnoreCase(foodType))
                .collect(Collectors.toList());
    }

    public Truck getById(int id) {
        return truckRepository.findById(id).orElse(null);
    }

    // The dishes of one truck; with a maxPrice, only the dishes that cost that much or less
    public List<MenuItem> getMenu(int truckId, BigDecimal maxPrice) {
        List<MenuItem> items = menuItemRepository.findByTruckId(truckId);

        return items.stream()
                // Ticket 6, report A: this was >= 0, which kept the dishes that cost MORE than the maximum
                .filter(item -> maxPrice == null || item.getPrice().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
    }

    // Ticket 4: no duplicates.
    // Returns null when a truck with the same name already works in the same city
    public Truck create(Truck truck) {
        if (truckRepository.existsByNameAndCity(truck.getName(), truck.getCity())) {
            return null;
        }

        // id 0 means "new": save inserts a row and MySQL gives the id
        truck.setTruckId(0);
        return truckRepository.save(truck);
    }

    // Returns null when there is no truck with this id
    public Truck update(int id, Truck truck) {
        Truck existing = truckRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        // PUT replaces the truck: copy every field from the request
        existing.setName(truck.getName());
        existing.setCity(truck.getCity());
        // Ticket 6, report B: this copied the food type from the existing truck itself, so it never changed
        existing.setFoodType(truck.getFoodType());
        existing.setDescription(truck.getDescription());
        return truckRepository.save(existing);
    }

    public void delete(int id) {
        truckRepository.deleteById(id);
    }
}
