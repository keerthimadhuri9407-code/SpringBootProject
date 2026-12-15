package com.rentease.repository;

import com.rentease.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByVendorId(Long vendorId);

    List<Item> findByCategoryId(Long categoryId);

    List<Item> findByTitleContainingIgnoreCase(String keyword);
}