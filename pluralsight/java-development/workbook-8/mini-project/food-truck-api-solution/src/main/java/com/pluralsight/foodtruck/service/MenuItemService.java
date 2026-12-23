package com.pluralsight.foodtruck.service;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// The work on menu items: reading and saving dishes.
// Ticket 1: the five method bodies.
@Service
public class MenuItemService {
    private final MenuItemRepository menuItemRepository;

    public MenuItemService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    public MenuItem getById(int id) {
        return menuItemRepository.findById(id).orElse(null);
    }

    public MenuItem create(MenuItem menuItem) {
        // id 0 means "new", even if the body carried an id
        menuItem.setMenuItemId(0);
        return menuItemRepository.save(menuItem);
    }

    // Returns null when there is no menu item with this id
    public MenuItem update(int id, MenuItem menuItem) {
        MenuItem existing = menuItemRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setTruckId(menuItem.getTruckId());
        existing.setName(menuItem.getName());
        existing.setPrice(menuItem.getPrice());
        existing.setVegetarian(menuItem.isVegetarian());
        return menuItemRepository.save(existing);
    }

    public void delete(int id) {
        menuItemRepository.deleteById(id);
    }
}
