package com.systemdesign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/restaurants")
public class RestuarantController {

    @Autowired
    RestaurantRepo repo;

    @GetMapping("/{id}")
    public Restaurant getRestaurantById(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    @GetMapping
    public List<Restaurant> getall() {
        return repo.findAll();
    }

    @PostMapping
    public Restaurant addRestuarant(@RequestBody Restaurant restaurant) {
        return repo.save(restaurant);
    }

    @PutMapping("/{id}")
    public Restaurant updateResturant(@PathVariable Long id, @RequestBody Restaurant updated) {
        Restaurant found = repo.findById(id).orElseThrow();
        found.setName(updated.getName());
        found.setLocation(updated.getLocation());
        return repo.save(found);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
