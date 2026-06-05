package com.drinkmart.config;

import com.drinkmart.entity.*;
import com.drinkmart.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Seeds the database with sales transaction history, payments, and product stock
 * over the last 30 days to populate the Sales Analytics dashboard on first launch.
 */
@Component
@org.springframework.core.annotation.Order(2)
@RequiredArgsConstructor
@Slf4j
public class SalesDataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final StockManagementRepository stockManagementRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Clean up previously seeded mock orders starting with "ORD-" to remove dummy chart data
        List<Order> mockOrders = orderRepository.findAll().stream()
                .filter(o -> o.getOrderNumber() != null && o.getOrderNumber().startsWith("ORD-"))
                .toList();
        if (!mockOrders.isEmpty()) {
            log.info("Cleaning up {} existing mock orders to remove dummy chart data...", mockOrders.size());
            for (Order o : mockOrders) {
                o.setPayment(null);
                orderRepository.save(o);
            }
            List<Payment> mockPayments = paymentRepository.findAll().stream()
                    .filter(p -> p.getTransactionId() != null && p.getTransactionId().startsWith("TXN-"))
                    .toList();
            paymentRepository.deleteAll(mockPayments);
            orderRepository.deleteAll(mockOrders);
            log.info("✅ Successfully cleaned up existing dummy chart data.");
        }

        // Ensure categories exist
        List<Category> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            log.warn("⚠️ No categories found in database. SalesDataSeeder requires categories to be seeded first.");
            return;
        }

        // Seed products if not present
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            products = seedMockProducts(categories);
        } else {
            // Check if any product needs costPrice populated
            boolean updatedCostPrice = false;
            for (Product p : products) {
                if (p.getCostPrice() == null) {
                    p.setCostPrice(p.getPrice().multiply(BigDecimal.valueOf(0.6))); // Default cost: 60% of price
                    productRepository.save(p);
                    updatedCostPrice = true;
                }
            }
            if (updatedCostPrice) {
                log.info("Updated existing products with default cost prices (60% of price).");
            }
        }

        log.info("Skipping seeding of mock orders and payments to keep charts clean.");
    }

    private List<Product> seedMockProducts(List<Category> categories) {
        log.info("Seeding initial mock products for DrinkMart...");
        Map<String, Category> catMap = new HashMap<>();
        for (Category c : categories) {
            catMap.put(c.getCategoryName(), c);
        }

        List<Product> list = new ArrayList<>();

        // Cold Drinks
        Category coldDrinks = catMap.get("Cold Drinks");
        if (coldDrinks != null) {
            list.add(createProduct("Coca Cola", "Coca-Cola", "Chilled classic cola beverage", coldDrinks, BigDecimal.valueOf(40.00), BigDecimal.valueOf(24.00), 120));
            list.add(createProduct("Pepsi", "PepsiCo", "Refreshing Pepsi cola beverage", coldDrinks, BigDecimal.valueOf(38.00), BigDecimal.valueOf(22.80), 100));
            list.add(createProduct("Red Bull", "Red Bull", "Premium energy drink", coldDrinks, BigDecimal.valueOf(125.00), BigDecimal.valueOf(75.00), 45));
            list.add(createProduct("Sprite", "Coca-Cola", "Chilled lemon-lime soda", coldDrinks, BigDecimal.valueOf(40.00), BigDecimal.valueOf(24.00), 8)); // low stock alert
            list.add(createProduct("Monster Energy", "Monster", "Energy drink can", coldDrinks, BigDecimal.valueOf(110.00), BigDecimal.valueOf(66.00), 55));
        }

        // Chocolate
        Category chocolate = catMap.get("Chocolate");
        if (chocolate != null) {
            list.add(createProduct("Dairy Milk Silk", "Cadbury", "Rich milk chocolate bar", chocolate, BigDecimal.valueOf(80.00), BigDecimal.valueOf(48.00), 90));
            list.add(createProduct("Snickers", "Mars", "Peanut filled chocolate bar", chocolate, BigDecimal.valueOf(50.00), BigDecimal.valueOf(30.00), 5)); // low stock alert
            list.add(createProduct("KitKat", "Nestle", "Crispy wafer chocolate share bag", chocolate, BigDecimal.valueOf(30.00), BigDecimal.valueOf(18.00), 70));
            list.add(createProduct("Ferrero Rocher", "Ferrero", "Premium hazelnut chocolates", chocolate, BigDecimal.valueOf(350.00), BigDecimal.valueOf(210.00), 20));
        }

        // Snacks
        Category snacks = catMap.get("Snacks");
        if (snacks != null) {
            list.add(createProduct("Lay's Classic Salted", "Lay's", "Crispy salted potato chips", snacks, BigDecimal.valueOf(20.00), BigDecimal.valueOf(12.00), 150));
            list.add(createProduct("Kurkure Masala Munch", "Kurkure", "Spicy crunchy snacks", snacks, BigDecimal.valueOf(20.00), BigDecimal.valueOf(12.00), 120));
            list.add(createProduct("Bingo Mad Angles", "ITC", "Achaari Masti triangle chips", snacks, BigDecimal.valueOf(20.00), BigDecimal.valueOf(12.00), 4)); // low stock alert
            list.add(createProduct("Pringles Sour Cream", "Pringles", "Potato crisps container", snacks, BigDecimal.valueOf(109.00), BigDecimal.valueOf(65.40), 30));
        }

        // Biscuits
        Category biscuits = catMap.get("Biscuits");
        if (biscuits != null) {
            list.add(createProduct("Oreo Vanilla", "Cadbury", "Chocolate sandwich cookies", biscuits, BigDecimal.valueOf(35.00), BigDecimal.valueOf(21.00), 80));
            list.add(createProduct("Good Day Cashew", "Britannia", "Rich butter cashew cookies", biscuits, BigDecimal.valueOf(30.00), BigDecimal.valueOf(18.00), 110));
        }

        // Dairy Products
        Category dairy = catMap.get("Dairy Products");
        if (dairy != null) {
            list.add(createProduct("Amul Butter", "Amul", "Pasteurised butter block", dairy, BigDecimal.valueOf(56.00), BigDecimal.valueOf(33.60), 60));
            list.add(createProduct("Amul Taaza Milk", "Amul", "Fresh toned milk packet", dairy, BigDecimal.valueOf(27.00), BigDecimal.valueOf(16.20), 15));
        }

        return productRepository.saveAll(list);
    }

    private Product createProduct(String name, String brand, String desc, Category cat, BigDecimal price, BigDecimal costPrice, int stock) {
        Product p = Product.builder()
                .productName(name)
                .brand(brand)
                .description(desc)
                .category(cat)
                .price(price)
                .costPrice(costPrice)
                .stock(stock)
                .rating(BigDecimal.valueOf(4.0 + Math.random()))
                .build();
        p = productRepository.save(p);

        StockManagement sm = StockManagement.builder()
                .product(p)
                .availableStock(stock)
                .lowStockThreshold(10)
                .build();
        stockManagementRepository.save(sm);

        p.setStockManagement(sm);
        return productRepository.save(p);
    }

}
