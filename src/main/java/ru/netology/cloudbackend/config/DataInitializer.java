package ru.netology.cloudbackend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.netology.cloudbackend.model.User;
import ru.netology.cloudbackend.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        // Создаём тестового пользователя
        if (!userRepository.existsByLogin("test@test.com")) {
            User testUser = new User();
            testUser.setLogin("test@test.com");
            testUser.setPassword("test123");
            userRepository.save(testUser);

            System.out.println("✅ Created test user: login=test@test.com, password=test123");
        }
    }
}
