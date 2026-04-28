package com.clearbid.api.repository;

import com.clearbid.api.model.Listing;
import com.clearbid.api.model.ListingStatus;
import com.clearbid.api.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    @Override
    @EntityGraph(attributePaths = "seller")
    Optional<Listing> findById(Long id);

    @EntityGraph(attributePaths = "seller")
    List<Listing> findByStatusOrderByCreatedAtDesc(ListingStatus status);

    @EntityGraph(attributePaths = "seller")
    List<Listing> findBySellerOrderByCreatedAtDesc(User seller);

    @EntityGraph(attributePaths = "seller")
    List<Listing> findByStatusAndDeadlineBefore(ListingStatus status, Instant time);
}
