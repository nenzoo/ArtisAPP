package com.artisanlink.service.repository;

import com.artisanlink.service.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

    @Query("SELECT s FROM Service s WHERE (:category IS NULL OR s.category = :category) AND (:city IS NULL OR s.city = :city)")
    List<Service> search(@Param("category") String category, @Param("city") String city);

    /**
     * Récupère tous les services d'un artisan
     */
    List<Service> findByArtisanId(Long artisanId);

    /**
     * Récupère les services d'un artisan filtrés par statut actif
     */
    List<Service> findByArtisanIdAndActive(Long artisanId, Boolean active);
}
