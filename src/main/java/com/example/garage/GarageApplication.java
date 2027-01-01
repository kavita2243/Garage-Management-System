package com.example.garage;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.garage.inventory.ParkingSpot;
import com.example.garage.inventory.SpotRepository;

@SpringBootApplication
public class GarageApplication {
    public static void main(String[] args) {
        SpringApplication.run(GarageApplication.class, args);
    }

    /** Demo data: 2 floors, 2 bays, 3 spots each. */
    @Bean
    CommandLineRunner seed(SpotRepository spots) {
        return args -> {
            if (spots.count() > 0) return;   // already seeded
            for (int floor = 1; floor <= 2; floor++)
                for (String bay : new String[] {"A", "B"})
                    for (int n = 1; n <= 3; n++)
                        spots.save(new ParkingSpot(floor, bay, n));
        };
    }
}
