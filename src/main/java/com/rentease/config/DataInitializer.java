package com.rentease.config;

import com.rentease.entity.Category;
import com.rentease.entity.Role;
import com.rentease.entity.User;
import com.rentease.repository.CategoryRepository;
import com.rentease.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(CategoryRepository categoryRepository,
                               UserRepository userRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (categoryRepository.count() == 0) {
                for (String name : List.of("Cameras", "Laptops", "Projectors", "Audio Equipment", "Tools", "Other")) {
                    Category c = new Category();
                    c.setName(name);
                    categoryRepository.save(c);
                }
            }

            if (!userRepository.existsByEmail("admin@rentease.com")) {
                User admin = new User();
                admin.setName("Admin");
                admin.setEmail("admin@rentease.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}