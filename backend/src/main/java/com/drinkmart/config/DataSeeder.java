package com.drinkmart.config;

import com.drinkmart.entity.Category;
import com.drinkmart.entity.Role;
import com.drinkmart.entity.User;
import com.drinkmart.repository.CategoryRepository;
import com.drinkmart.repository.RoleRepository;
import com.drinkmart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;

/**
 * Seeds the database with initial roles, default admin user, and product categories
 * on first startup.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            seedRoles();
            seedAdminUser();
            seedCategories();
        };
    }

    private void seedRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.save(Role.builder().roleName("ROLE_USER").build());
            roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build());
            log.info("✅ Default roles seeded: ROLE_USER, ROLE_ADMIN");
        }
    }

    private void seedAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                    .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));

            User admin = User.builder()
                    .username("admin")
                    .email("admin@drinkmart.com")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(Set.of(adminRole))
                    .build();

            userRepository.save(admin);
            log.info("✅ Default admin user created — username: admin, password: admin123");
        }
    }

    private void seedCategories() {
        if (categoryRepository.count() == 0) {
            List<Category> categories = List.of(
                    Category.builder().categoryName("Cold Drinks").description("Refreshing cold beverages including sodas, juices, and energy drinks").build(),
                    Category.builder().categoryName("Pan").description("Traditional pan masala and mouth freshener products").build(),
                    Category.builder().categoryName("Chocolate").description("Premium chocolates, candies, and confectioneries").build(),
                    Category.builder().categoryName("Biscuits").description("Crunchy biscuits, cookies, and crackers").build(),
                    Category.builder().categoryName("Dairy Products").description("Fresh dairy products including milk, curd, and lassi").build(),
                    Category.builder().categoryName("Snacks").description("Tasty chips, namkeen, and snack items").build()
            );
            categoryRepository.saveAll(categories);
            log.info("✅ Product categories seeded: {}", categories.stream().map(Category::getCategoryName).toList());
        }
    }
}
