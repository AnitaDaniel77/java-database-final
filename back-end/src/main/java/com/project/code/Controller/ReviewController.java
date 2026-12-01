package com.project.code.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.Customer;
import com.project.code.Model.Review;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.ReviewRepository;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository; // MongoDB

    @Autowired
    private CustomerRepository customerRepository; // MySQL

    // GET /reviews/{storeId}/{productId}
    @GetMapping("/{storeId}/{productId}")
    public Map<String, Object> getReviews(@PathVariable("storeId") Long storeId,
                                          @PathVariable("productId") Long productId) {
        List<Review> reviews = reviewRepository.findByStoreIdAndProductId(storeId, productId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Review review : reviews) {
            Map<String, Object> item = new HashMap<>();
            item.put("comment", review.getComment());
            item.put("review", review.getComment()); // reviews.html reads review.review
            item.put("rating", review.getRating());

            Customer customer = customerRepository.findByid(review.getCustomerId()); // name lives in MySQL
            item.put("customerName", customer != null ? customer.getName() : "Unknown");

            result.add(item);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("reviews", result);
        return response;
    }

    // GET /reviews: every review, no filter
    @GetMapping
    public Map<String, Object> getAllReviews() {
        Map<String, Object> response = new HashMap<>();
        response.put("reviews", reviewRepository.findAll());
        return response;
    }
}