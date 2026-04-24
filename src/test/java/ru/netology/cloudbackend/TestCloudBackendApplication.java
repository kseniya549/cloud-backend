package ru.netology.cloudbackend;

import org.springframework.boot.SpringApplication;

public class TestCloudBackendApplication {

    public static void main(String[] args) {
        SpringApplication.from(CloudBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
