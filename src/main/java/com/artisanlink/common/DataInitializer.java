package com.artisanlink.common;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

        @Override
        @Transactional
        public void run(String... args) throws Exception {
                System.out.println(">>> Vérification de l'initialisation des données...");
                // Manual data seeding removed for Sprint 4 cleanup.
                // Data will be created organically via the application.
                System.out.println(">>> Initialisation automatique désactivée pour la production/clean-up.");
        }
}
