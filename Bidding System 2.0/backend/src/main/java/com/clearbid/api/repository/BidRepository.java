package com.clearbid.api.repository;

import com.clearbid.api.model.Bid;
import com.clearbid.api.model.Listing;
import com.clearbid.api.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    @Override
    @EntityGraph(attributePaths = {"listing", "listing.seller", "bidder"})
    java.util.Optional<Bid> findById(Long id);

    @EntityGraph(attributePaths = {"listing", "listing.seller", "bidder"})
    List<Bid> findByListingOrderByAmountDescBidTimeDesc(Listing listing);

    @EntityGraph(attributePaths = {"listing", "listing.seller", "bidder"})
    List<Bid> findByBidderOrderByBidTimeDesc(User bidder);
}
