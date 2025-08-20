package com.example.store.web;

import com.example.store.domain.Store;
import com.example.store.domain.User;
import com.example.store.dto.StoreDtos.CreateStoreRequest;
import com.example.store.dto.UserDtos.CreateUserRequest;
import com.example.store.dto.UserDtos.UserSummary;
import com.example.store.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {
    private final AdminService admin;
    public AdminController(AdminService admin) { this.admin = admin; }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest req) {
        return ResponseEntity.ok(admin.createUser(req));
    }

    @PostMapping("/stores")
    public ResponseEntity<Store> createStore(@RequestBody CreateStoreRequest req) {
        return ResponseEntity.ok(admin.createStore(req));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Long>> dashboard() {
        Map<String, Long> map = new HashMap<>();
        map.put("totalUsers", admin.totalUsers());
        map.put("totalStores", admin.totalStores());
        map.put("totalRatings", admin.totalRatings());
        return ResponseEntity.ok(map);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummary>> listUsers(@RequestParam(value = "q", required = false) String q) {
        return ResponseEntity.ok(admin.listUsers(q));
    }

    @GetMapping("/stores")
    public ResponseEntity<List<Store>> listStores() {
        return ResponseEntity.ok(admin.listStores());
    }
}
