package com.drinkmart.service;

import com.drinkmart.dto.DashboardResponse;
import com.drinkmart.entity.Category;
import com.drinkmart.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dashboard analytics service — aggregates data for the admin panel.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final StockManagementRepository stockManagementRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardAnalytics() {
        List<Category> categories = categoryRepository.findAll();

        Map<String, Long> categoryWiseProductCount = new LinkedHashMap<>();
        Map<String, Long> categoryWiseStockCount = new LinkedHashMap<>();

        for (Category category : categories) {
            long productCount = productRepository.countByCategoryId(category.getId());
            long stockCount = productRepository.sumStockByCategoryId(category.getId());
            categoryWiseProductCount.put(category.getCategoryName(), productCount);
            categoryWiseStockCount.put(category.getCategoryName(), stockCount);
        }

        return DashboardResponse.builder()
                .totalProducts(productRepository.count())
                .totalCategories(categoryRepository.count())
                .totalUsers(userRepository.count())
                .lowStockProductCount(stockManagementRepository.countLowStockItems())
                .outOfStockProductCount(stockManagementRepository.countOutOfStockItems())
                .categoryWiseProductCount(categoryWiseProductCount)
                .categoryWiseStockCount(categoryWiseStockCount)
                .build();
    }
}
