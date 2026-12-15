package com.rentease.repository;

import com.rentease.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByItemVendorId(Long vendorId);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.item.id = :itemId " +
           "AND b.status IN (com.rentease.entity.BookingStatus.PENDING, com.rentease.entity.BookingStatus.APPROVED) " +
           "AND b.startDate <= :endDate AND b.endDate >= :startDate")
    boolean existsOverlap(@Param("itemId") Long itemId,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate);
}