package com.example.demo.controller;

import com.example.demo.exception.InvalidItemDataException;
import com.example.demo.model.Item;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/items")
public class ApiController {

    private List<Item> items = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<Item>> getAllItems() {
        return ResponseEntity.ok(items);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Item> createItem(@RequestBody Item item) {
        validateItemForCreateOrUpdate(item);
        // Atribui um novo ID para garantir que seja único
        item.setId(counter.incrementAndGet());
        items.add(item);
        // Retorna o status 201 Created, que é a prática correta
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return items.stream()
                .filter(item -> id.equals(item.getId()))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // New endpoint: update an existing item
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Item> updateItem(@PathVariable Long id, @RequestBody Item updated) {
        validateItemForCreateOrUpdate(updated);
        for (int i = 0; i < items.size(); i++) {
            Item current = items.get(i);
            if (id.equals(current.getId())) {
                // Keep the original id
                current.setName(updated.getName());
                current.setDescription(updated.getDescription());
                return ResponseEntity.ok(current);
            }
        }
        return ResponseEntity.notFound().build();
    }

    // New endpoint: delete an item
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        for (int i = 0; i < items.size(); i++) {
            if (id.equals(items.get(i).getId())) {
                items.remove(i);
                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    private void validateItemForCreateOrUpdate(Item item) {
        if (item == null) {
            throw new InvalidItemDataException("Item cannot be null");
        }
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new InvalidItemDataException("Item name is required");
        }
        if (item.getDescription() == null || item.getDescription().trim().isEmpty()) {
            throw new InvalidItemDataException("Item description is required");
        }
    }
}