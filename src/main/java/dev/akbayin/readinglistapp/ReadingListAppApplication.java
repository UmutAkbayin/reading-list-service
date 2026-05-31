package dev.akbayin.readinglistapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class ReadingListAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReadingListAppApplication.class, args);
    }

}
