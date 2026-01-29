package com.artisanlink.artisan.repository;

import com.artisanlink.artisan.model.ArtisanProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArtisanRepository extends JpaRepository<ArtisanProfile, Long> {
    Optional<ArtisanProfile> findByUserId(Long userId);

    Optional<ArtisanProfile> findByUser(com.artisanlink.user.model.User user);

    /**
     * Récupère un profil artisan par le Firebase UID de l'utilisateur
     */
    @org.springframework.data.jpa.repository.Query("SELECT a FROM ArtisanProfile a WHERE a.user.firebaseUid = :firebaseUid")
    Optional<ArtisanProfile> findByUserFirebaseUid(String firebaseUid);

    /**
     * Récupère un profil artisan avec ses services et son utilisateur chargés
     * Utilise JOIN FETCH pour éviter les LazyInitializationException
     */
    @org.springframework.data.jpa.repository.Query("SELECT a FROM ArtisanProfile a " +
            "LEFT JOIN FETCH a.services " +
            "JOIN FETCH a.user " +
            "WHERE a.id = :id")
    Optional<ArtisanProfile> findByIdWithServices(Long id);
}
