package com.hospital.repository;

import com.hospital.entity.MedicalService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalServiceRepository extends JpaRepository<MedicalService, Long> {

    Optional<MedicalService> findByServiceCode(String serviceCode);

    List<MedicalService> findByCategory(MedicalService.ServiceCategory category);

    List<MedicalService> findByActiveTrue();

    List<MedicalService> findByActiveFalse();

    @Query("SELECT ms FROM MedicalService ms WHERE LOWER(ms.serviceName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ms.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<MedicalService> searchByNameOrDescription(@Param("searchTerm") String searchTerm);

    @Query("SELECT ms FROM MedicalService ms WHERE ms.price BETWEEN :minPrice AND :maxPrice")
    List<MedicalService> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT ms FROM MedicalService ms WHERE ms.category = :category AND ms.active = true ORDER BY ms.serviceName")
    List<MedicalService> findActiveByCategoryOrderByName(@Param("category") MedicalService.ServiceCategory category);

    @Query("SELECT ms FROM MedicalService ms WHERE ms.price > :price AND ms.active = true")
    List<MedicalService> findActiveServicesAbovePrice(@Param("price") BigDecimal price);

    @Query("SELECT ms FROM MedicalService ms WHERE ms.price < :price AND ms.active = true")
    List<MedicalService> findActiveServicesBelowPrice(@Param("price") BigDecimal price);

    @Query("SELECT ms.category, COUNT(ms) FROM MedicalService ms WHERE ms.active = true GROUP BY ms.category")
    List<Object[]> getServiceCountByCategory();

    @Query("SELECT AVG(ms.price) FROM MedicalService ms WHERE ms.category = :category AND ms.active = true")
    BigDecimal getAveragePriceByCategory(@Param("category") MedicalService.ServiceCategory category);

    @Query("SELECT ms FROM MedicalService ms WHERE ms.active = true ORDER BY ms.price DESC")
    List<MedicalService> findActiveServicesOrderByPriceDesc();

    @Query("SELECT ms FROM MedicalService ms WHERE ms.active = true ORDER BY ms.price ASC")
    List<MedicalService> findActiveServicesOrderByPriceAsc();

    @Query("SELECT COUNT(ms) FROM MedicalService ms WHERE ms.active = :active")
    Long countByActiveStatus(@Param("active") boolean active);

    @Query("SELECT ms FROM MedicalService ms WHERE ms.taxRate > :taxRate AND ms.active = true")
    List<MedicalService> findActiveServicesWithTaxRateAbove(@Param("taxRate") BigDecimal taxRate);

    List<MedicalService> findByCategoryAndActiveTrueOrderByServiceName(MedicalService.ServiceCategory category);
}
