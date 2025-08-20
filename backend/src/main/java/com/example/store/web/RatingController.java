package com.example.store.web;

import com.example.store.dto.RatingDtos.SubmitRatingRequest;
import com.example.store.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin
public class RatingController {
    private final RatingService ratings;
    public RatingController(RatingService ratings) { this.ratings = ratings; }

    @PostMapping("/{storeId}")
    public ResponseEntity<Void> submit(@RequestHeader("X-User-Id") Long userId,
                                       @PathVariable Long storeId,
                                       @Valid @RequestBody SubmitRatingRequest req) {
        ratings.submitOrUpdate(userId, storeId, req);
        return ResponseEntity.ok().build();
    }
}
