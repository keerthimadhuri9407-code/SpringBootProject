package com.rentease.controller;

import com.rentease.dto.ItemResponse;
import com.rentease.service.ItemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> search(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Long categoryId) {
        return itemService.search(keyword, categoryId);
    }

    @GetMapping("/{id}")
    public ItemResponse getById(@PathVariable Long id) {
        return itemService.getById(id);
    }
}