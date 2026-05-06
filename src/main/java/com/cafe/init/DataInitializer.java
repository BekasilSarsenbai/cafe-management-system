package com.cafe.init;

import com.cafe.model.Category;
import com.cafe.model.MenuItem;
import com.cafe.model.User;
import com.cafe.repository.CategoryRepository;
import com.cafe.repository.MenuItemRepository;
import com.cafe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedCategoriesAndMenu();
        seedUsers();
    }

    private void seedCategoriesAndMenu() {
        if (categoryRepository.count() != 0) {
            log.info("Categories already present, skipping category seeding");
            return;
        }

        log.info("Seeding categories and menu items");

        Category hot = categoryRepository.save(Category.builder()
                .name("Горячие напитки")
                .description("Кофе, чай, какао")
                .build());

        Category cold = categoryRepository.save(Category.builder()
                .name("Холодные напитки")
                .description("Соки, лимонады, смузи")
                .build());

        Category desserts = categoryRepository.save(Category.builder()
                .name("Десерты")
                .description("Торты, пирожные, печенье")
                .build());

        if (menuItemRepository.count() == 0) {
            menuItemRepository.save(MenuItem.builder()
                    .name("Капучино")
                    .price(new BigDecimal("1200"))
                    .available(true)
                    .category(hot)
                    .build());

            menuItemRepository.save(MenuItem.builder()
                    .name("Латте")
                    .price(new BigDecimal("1400"))
                    .available(true)
                    .category(hot)
                    .build());

            menuItemRepository.save(MenuItem.builder()
                    .name("Американо")
                    .price(new BigDecimal("900"))
                    .available(true)
                    .category(hot)
                    .build());

            menuItemRepository.save(MenuItem.builder()
                    .name("Холодный чай")
                    .price(new BigDecimal("800"))
                    .available(true)
                    .category(cold)
                    .build());

            menuItemRepository.save(MenuItem.builder()
                    .name("Лимонад")
                    .price(new BigDecimal("1000"))
                    .available(true)
                    .category(cold)
                    .build());

            menuItemRepository.save(MenuItem.builder()
                    .name("Чизкейк")
                    .price(new BigDecimal("1500"))
                    .available(true)
                    .category(desserts)
                    .build());

            menuItemRepository.save(MenuItem.builder()
                    .name("Тирамису")
                    .price(new BigDecimal("1800"))
                    .available(true)
                    .category(desserts)
                    .build());
        }
    }

    private void seedUsers() {
        if (userRepository.count() != 0) {
            log.info("Users already present, skipping user seeding");
            return;
        }

        log.info("Seeding users");

        userRepository.save(User.builder()
                .name("Admin")
                .email("admin@cafe.com")
                .password(passwordEncoder.encode("admin123"))
                .role("ADMIN")
                .build());

        userRepository.save(User.builder()
                .name("Иван Иванов")
                .email("user@cafe.com")
                .password(passwordEncoder.encode("user123"))
                .role("USER")
                .build());
    }
}
