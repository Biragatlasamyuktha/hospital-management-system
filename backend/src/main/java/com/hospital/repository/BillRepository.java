package com.hospital.repository;

import com.hospital.entity.Bill;
import com.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByBillNumber(String billNumber);

    List<Bill> findByPatient(Patient patient);

    List<Bill> findByPatientId(Long patientId);

    List<Bill> findByStatus(Bill.BillStatus status);

    List<Bill> findByType(Bill.BillType type);

    List<Bill> findByBillDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT b FROM Bill b WHERE b.dueDate < :currentDate AND b.status IN ('PENDING', 'PARTIALLY_PAID')")
    List<Bill> findOverdueBills(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT b FROM Bill b WHERE b.patient.id = :patientId AND b.status IN ('PENDING', 'PARTIALLY_PAID')")
    List<Bill> findUnpaidBillsByPatient(@Param("patientId") Long patientId);

    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE b.status = 'PAID' AND b.billDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenueBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(b.totalAmount - b.paidAmount) FROM Bill b WHERE b.status IN ('PENDING', 'PARTIALLY_PAID')")
    BigDecimal getTotalOutstandingAmount();

    @Query("SELECT b FROM Bill b WHERE b.patient.id = :patientId ORDER BY b.billDate DESC")
    List<Bill> findByPatientOrderByDateDesc(@Param("patientId") Long patientId);

    @Query("SELECT COUNT(b) FROM Bill b WHERE b.status = :status")
    Long countByStatus(@Param("status") Bill.BillStatus status);

    @Query("SELECT b FROM Bill b WHERE LOWER(b.patient.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.patient.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.billNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Bill> searchBills(@Param("searchTerm") String searchTerm);

    @Query("SELECT b FROM Bill b WHERE b.totalAmount > :amount")
    List<Bill> findBillsAboveAmount(@Param("amount") BigDecimal amount);

    @Query("SELECT b FROM Bill b WHERE b.insuranceClaimNumber IS NOT NULL")
    List<Bill> findBillsWithInsurance();
}
