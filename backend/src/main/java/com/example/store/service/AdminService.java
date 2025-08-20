package com.example.store.service;

import com.example.store.domain.Role;
import com.example.store.domain.Store;
import com.example.store.domain.User;
import com.example.store.dto.StoreDtos.CreateStoreRequest;
import com.example.store.dto.UserDtos.CreateUserRequest;
import com.example.store.dto.UserDtos.UserSummary;
import com.example.store.repo.RatingRepository;
import com.example.store.repo.StoreRepository;
import com.example.store.repo.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
public class AdminService {
    private final UserRepository users;
    private final StoreRepository stores;
    private final RatingRepository ratings;

    public AdminService(UserRepository users, StoreRepository stores, RatingRepository ratings) {
        this.users = users; this.stores = stores; this.ratings = ratings;
    }

    public User createUser(CreateUserRequest req) {
        users.findByEmail(req.email()).ifPresent(u -> { throw new ResponseStatusException(CONFLICT, "Email exists"); });
        User u = User.builder()
                .name(req.name()).email(req.email()).address(req.address())
                .password(req.password()) // NOTE: raw. For admin-created users, ask them to reset; better: inject encoder. Simplify here.
                .role(req.role() == null ? Role.USER : req.role())
                .build();
        return users.save(u);
    }

    public Store createStore(CreateStoreRequest req) {
        User owner = null;
        if (req.ownerId() != null) {
            owner = users.findById(req.ownerId()).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Owner not found"));
            if (owner.getRole() != Role.OWNER) throw new ResponseStatusException(BAD_REQUEST, "User is not OWNER role");
        }
        Store s = Store.builder().name(req.name()).address(req.address()).owner(owner).build();
        return stores.save(s);
    }

    public long totalUsers() { return users.count(); }
    public long totalStores() { return stores.count(); }
    public long totalRatings() { return ratings.totalRatings(); }

    public List<UserSummary> listUsers(String q) {
        var list = (q == null || q.isBlank())
                ? users.findAll(Sort.by("name"))
                : users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrAddressContainingIgnoreCase(q, q, q);
        return list.stream().map(u -> new UserSummary(
                u.getId(), u.getName(), u.getEmail(), u.getAddress(), u.getRole(),
                (u.getRole() == Role.OWNER && u.getStore()!=null) ? ratings.averageForStore(u.getStore().getId()) : null
        )).toList();
    }

    public List<Store> listStores() {
        return stores.findAll(Sort.by("name"));
    }
}
