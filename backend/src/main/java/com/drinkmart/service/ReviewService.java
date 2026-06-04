package com.drinkmart.service;

import com.drinkmart.dto.ReviewRequest;
import com.drinkmart.dto.ReviewResponse;
import com.drinkmart.entity.Product;
import com.drinkmart.entity.Review;
import com.drinkmart.exception.ResourceNotFoundException;
import com.drinkmart.mapper.EntityMapper;
import com.drinkmart.repository.ProductRepository;
import com.drinkmart.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Review service — handles product reviews and rating recalculation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByProductId(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }
        return reviewRepository.findByProductId(productId, pageable).map(mapper::toReviewResponse);
    }

    @Transactional
    public ReviewResponse createReview(Long productId, ReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Review review = mapper.toReviewEntity(request, product);
        review = reviewRepository.save(review);

        // Recalculate average rating for the product
        BigDecimal avgRating = reviewRepository.getAverageRatingByProductId(productId);
        if (avgRating != null) {
            product.setRating(avgRating.setScale(1, java.math.RoundingMode.HALF_UP));
            productRepository.save(product);
        }

        log.info("Review added for product '{}' by {}: {}/5", product.getProductName(), request.getUsername(), request.getRating());
        return mapper.toReviewResponse(review);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        Long productId = review.getProduct().getId();
        reviewRepository.delete(review);

        // Recalculate average rating after deletion
        BigDecimal avgRating = reviewRepository.getAverageRatingByProductId(productId);
        Product product = review.getProduct();
        product.setRating(avgRating != null ? avgRating.setScale(1, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);
        productRepository.save(product);

        log.info("Review deleted (ID: {})", reviewId);
    }
}
