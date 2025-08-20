package com.example.store.repo;

import com.example.store.domain.Rating;
import com.example.store.domain.Store;
import com.example.store.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByUserAndStore(User user, Store store);
    List<Rating> findByStore(Store store);

    @Query("select avg(r.value) from Rating r where r.store.id = :storeId")
    Double averageForStore(Long storeId);

    @Query("select count(r) from Rating r")
    long totalRatings();
}
