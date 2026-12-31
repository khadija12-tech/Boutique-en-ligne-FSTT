package com.fstt.boutique;

import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component @RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UtilisateurRepository userRepo;
    private final CategorieRepository catRepo;
    private final ProduitRepository prodRepo;
    private final PasswordEncoder encoder;

    @Value("${app.admin.password:}")
    private String motDePasseAdmin;

    @Override
    public void run(String... args) {
        if (userRepo.findByEmail("admin@fstt.ac.ma").isEmpty()) {
            if (motDePasseAdmin.isBlank()) {
                log.warn("ADMIN_PASSWORD non défini : le compte administrateur n'est pas créé");
            } else {
                userRepo.save(new Utilisateur(null, "Admin", "FSTT", "admin@fstt.ac.ma", encoder.encode(motDePasseAdmin), "ADMIN"));
            }
        }
        if (catRepo.count() == 0) {
            var c1 = catRepo.save(new Categorie(null, "Articles FSTT", "Sweats, mugs et badges aux couleurs de la FSTT"));
            var c2 = catRepo.save(new Categorie(null, "Polycopiés", "Supports de cours et TD"));
            var c3 = catRepo.save(new Categorie(null, "Kits Électroniques", "Arduino, ESP32 et capteurs"));
            var c4 = catRepo.save(new Categorie(null, "Fournitures", "Cahiers, stylos et calculatrices"));

            prodRepo.save(new Produit(null, "Sweat à capuche FSTT", "Coton bleu marine avec logo FSTT brodé", 220.0, 25, 5, "", c1));
            prodRepo.save(new Produit(null, "Polycopié JEE & Spring Boot", "Cours complet LSI 2ème année", 35.0, 40, 10, "", c2));
            prodRepo.save(new Produit(null, "Kit Arduino Uno + Capteurs", "Idéal pour les TP AIoT et Systèmes Embarqués", 180.0, 12, 3, "", c3));
            prodRepo.save(new Produit(null, "Bloc-notes FSTT A4", "100 pages quadrillées", 20.0, 50, 10, "", c4));
        }
    }
}
