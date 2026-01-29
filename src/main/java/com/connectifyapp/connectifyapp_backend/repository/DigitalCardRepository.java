package com.connectifyapp.connectifyapp_backend.repository;

import com.connectifyapp.connectifyapp_backend.model.DigitalCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DigitalCardRepository extends JpaRepository<DigitalCard, Long> {

    List<DigitalCard> findByUserIdAndIsActiveTrue(Long userId);

    Optional<DigitalCard> findByIdAndIsActiveTrue(Long id);

    Optional<DigitalCard> findByUniqueSlugAndIsActiveTrueAndIsPublicTrue(String uniqueSlug);

    @Query("SELECT dc FROM DigitalCard dc WHERE dc.user.id = :userId AND dc.isActive = true ")
    List<DigitalCard> findActiveCardsByUserId(@Param("userId") Long userId);

    Boolean existsByUniqueSlug(String uniqueSlug);

    @Query("SELECT COUNT(dc) FROM DigitalCard dc WHERE dc.user.id = :userId AND dc.isActive = true")
    Long countActiveCardsByUserId(@Param("userId") Long userId);

//    @Query(value = "SELECT COUNT(*) FROM digital_cards.digital_cards WHERE is_active = true AND is_public = true", nativeQuery = true)
//    Long countPublicActiveCards();

    Long countByIsActiveTrueAndIsPublicTrue();
}
