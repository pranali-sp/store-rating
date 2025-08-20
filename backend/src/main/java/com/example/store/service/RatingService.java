package com.example.store.service;

import com.example.store.domain.Rating;
import com.example.store.domain.Store;
import com.example.store.domain.User;
import com.example.store.dto.RatingDtos.SubmitRatingRequest;
import com.example.store.repo.RatingRepository;
import com.example.store.repo.StoreRepository;
import com.example.store.repo.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@Service
public class RatingService {
    private final RatingRepository ratings;
    private final StoreRepository stores;
    private final UserRepository users;

    public RatingService(RatingRepository ratings, StoreRepository stores, UserRepository users) {
        this.ratings = ratings; this.stores = stores; this.users = users;
    }

    public void submitOrUpdate(Long userId, Long storeId, @Valid SubmitRatingRequest req) {
        User user = users.findById(userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
        Store store = stores.findById(storeId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Store not found"));

        Rating rating = ratings.findByUserAndStore(user, store).orElse(null);
        if (rating == null) {
            rating = Rating.builder().user(user).store(store).value(req.value()).build();
        } else {
            rating.setValue(req.value());
        }
        ratings.save(rating);
    }
}
