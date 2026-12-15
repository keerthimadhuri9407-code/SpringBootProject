package com.rentease.controller;

import com.rentease.dto.ItemRequest;
import com.rentease.dto.ItemResponse;
import com.rentease.service.ItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vendor/items")
public class VendorItemController {

    private final ItemService itemService;

    public VendorItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> myItems(Authentication auth) {
        return itemService.getVendorItems(auth.getName());
    }

    @PostMapping
    public ItemResponse create(Authentication auth, @RequestBody ItemRequest req) {
        return itemService.create(auth.getName(), req);
    }

    @PutMapping("/{id}")
    public ItemResponse update(Authentication auth, @PathVariable Long id, @RequestBody ItemRequest req) {
        return itemService.update(auth.getName(), id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable Long id) {
        itemService.delete(auth.getName(), id);
        return ResponseEntity.ok(Map.of("message", "Item deleted"));
    }
}