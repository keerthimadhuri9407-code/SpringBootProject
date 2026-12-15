package com.rentease.service;

import com.rentease.dto.ItemRequest;
import com.rentease.dto.ItemResponse;
import com.rentease.entity.Category;
import com.rentease.entity.Item;
import com.rentease.entity.User;
import com.rentease.repository.CategoryRepository;
import com.rentease.repository.ItemRepository;
import com.rentease.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ItemService(ItemRepository itemRepository,
                       CategoryRepository categoryRepository,
                       UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // ---------- public ----------

//    public List<ItemResponse> search(String keyword, Long categoryId) {
//        List<Item> items;
//        if (keyword != null && !keyword.isBlank()) {
//            items = itemRepository.findByTitleContainingIgnoreCase(keyword);
//        } else if (categoryId != null) {
//            items = itemRepository.findByCategoryId(categoryId);
//        } else {
//            items = itemRepository.findAll();
//        }
//        return items.stream().map(ItemResponse::from).toList();
//    }
    public List<ItemResponse> search(String keyword, Long categoryId) {

        List<Item> items = itemRepository.findAll();

        if (keyword != null && !keyword.isBlank()) {
            items = items.stream()
                    .filter(i -> i.getTitle()
                    .toLowerCase()
                    .contains(keyword.toLowerCase()))
                    .toList();
        }

        if (categoryId != null) {
            items = items.stream()
                    .filter(i -> i.getCategory() != null &&
                            i.getCategory().getId().equals(categoryId))
                    .toList();
        }

        return items.stream()
                .map(ItemResponse::from)
                .toList();
    }

    public ItemResponse getById(Long id) {
        return ItemResponse.from(findItem(id));
    }

    // ---------- vendor ----------

    public List<ItemResponse> getVendorItems(String email) {
        User vendor = findUser(email);
        return itemRepository.findByVendorId(vendor.getId())
                .stream().map(ItemResponse::from).toList();
    }

    public ItemResponse create(String email, ItemRequest req) {
        if (req.getTitle() == null || req.getTitle().isBlank() || req.getPricePerDay() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and pricePerDay are required");
        }

        Item item = new Item();
        item.setVendor(findUser(email));
        applyRequest(item, req);
        return ItemResponse.from(itemRepository.save(item));
    }

    public ItemResponse update(String email, Long id, ItemRequest req) {
        Item item = findOwnedItem(email, id);
        applyRequest(item, req);
        return ItemResponse.from(itemRepository.save(item));
    }

    public void delete(String email, Long id) {
        Item item = findOwnedItem(email, id);
        itemRepository.delete(item);
    }

    // ---------- helpers ----------

    private void applyRequest(Item item, ItemRequest req) {
        if (req.getTitle() != null) item.setTitle(req.getTitle());
        if (req.getDescription() != null) item.setDescription(req.getDescription());
        if (req.getPricePerDay() != null) item.setPricePerDay(req.getPricePerDay());
        if (req.getSecurityDeposit() != null) item.setSecurityDeposit(req.getSecurityDeposit());
        if (req.getImageUrl() != null) item.setImageUrl(req.getImageUrl());
        if (req.getAvailable() != null) item.setAvailable(req.getAvailable());
        if (req.getCategoryId() != null) {
            Category category = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid categoryId"));
            item.setCategory(category);
        }
    }

    private Item findItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Item findOwnedItem(String email, Long id) {
        Item item = findItem(id);
        User vendor = findUser(email);
        if (!item.getVendor().getId().equals(vendor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This item belongs to another vendor");
        }
        return item;
    }
}