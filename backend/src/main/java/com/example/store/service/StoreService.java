package com.example.store.service;

import com.example.store.domain.Rating;
import com.example.store.domain.Store;
import com.example.store.domain.User;
import com.example.store.dto.StoreDtos.StoreSummary;
import com.example.store.repo.RatingRepository;
import com.example.store.repo.StoreRepository;
import com.example.store.repo.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
public class StoreService {
    private final StoreRepository stores;
    private final RatingRepository ratings;
    private final UserRepository users;

    public StoreService(StoreRepository stores, RatingRepository ratings, UserRepository users) {
        this.stores = stores; this.ratings = ratings; this.users = users;
    }

    public Page<StoreSummary> listStores(Long userId, String q, int page, int size) {
        Page<Store> pageObj = (q==null || q.isBlank())
                ? stores.findAll(PageRequest.of(page, size))
                : stores.findByNameContainingIgnoreCaseOrAddressContainingIgnoreCase(q, q, PageRequest.of(page, size));
        return pageObj.map(s -> {
            Double avg = ratings.averageForStore(s.getId());
            Double userRating = null;
            if (userId != null) {
                var user = users.findById(userId).orElse(null);
                if (user != null) {
                    userRating = ratings.findByUserAndStore(user, s).map(Rating::getValue).map(Double::valueOf).orElse(null);
                }
            }
            return new StoreSummary(s.getId(), s.getName(), s.getAddress(), avg==null?0.0:avg, userRating);
        });
    }

    public List<Rating> ratingsForStoreOwner(Long ownerUserId) {
        User owner = users.findById(ownerUserId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Owner not found"));
        if (owner.getStore()==null) throw new ResponseStatusException(BAD_REQUEST, "Owner has no store assigned");
        return ratings.findByStore(owner.getStore());
    }

    public Double averageForOwnerStore(Long ownerUserId) {
        User owner = users.findById(ownerUserId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Owner not found"));
        if (owner.getStore()==null) throw new ResponseStatusException(BAD_REQUEST, "Owner has no store assigned");
        return ratings.averageForStore(owner.getStore().getId());
    }
}
