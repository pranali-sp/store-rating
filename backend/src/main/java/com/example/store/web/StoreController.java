package com.example.store.web;

import com.example.store.dto.StoreDtos.StoreSummary;
import com.example.store.service.StoreService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stores")
@CrossOrigin
public class StoreController {
    private final StoreService stores;
    public StoreController(StoreService stores) { this.stores = stores; }

    @GetMapping
    public ResponseEntity<Page<StoreSummary>> list(
            @RequestHeader(value="X-User-Id", required = false) Long userId,
            @RequestParam(value="q", required=false) String q,
            @RequestParam(value="page", defaultValue = "0") int page,
            @RequestParam(value="size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(stores.listStores(userId, q, page, size));
    }

    @GetMapping("/owner/ratings")
    public ResponseEntity<?> ratingsForOwner(@RequestHeader("X-User-Id") Long ownerUserId) {
        return ResponseEntity.ok(stores.ratingsForStoreOwner(ownerUserId));
    }

    @GetMapping("/owner/average")
    public ResponseEntity<Double> averageForOwner(@RequestHeader("X-User-Id") Long ownerUserId) {
        return ResponseEntity.ok(stores.averageForOwnerStore(ownerUserId));
    }
}
