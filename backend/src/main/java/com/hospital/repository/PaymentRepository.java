package com.hospital.repository;

import com.hospital.entity.Payment;
import com.hospital.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByBill(Bill bill);

    List<Payment> findByBillId(Long billId);

    List<Payment> findByPaymentMethod(Payment.PaymentMethod paymentMethod);

    List<Payment> findByStatus(Payment.PaymentStatus status);

    List<Payment> findByPaymentDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT p FROM Payment p WHERE p.bill.patient.id = :patientId")
    List<Payment> findByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT p FROM Payment p WHERE p.bill.id = :billId ORDER BY p.paymentDate DESC")
    List<Payment> findByBillIdOrderByDateDesc(@Param("billId") Long billId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'SUCCESSFUL' AND p.paymentDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalPaymentsBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.bill.id = :billId AND p.status = 'SUCCESSFUL'")
    BigDecimal getTotalPaidAmountByBillId(@Param("billId") Long billId);

    @Query("SELECT p.paymentMethod, COUNT(p) FROM Payment p WHERE p.status = 'SUCCESSFUL' GROUP BY p.paymentMethod")
    List<Object[]> getPaymentMethodStatistics();

    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' AND p.paymentDate < :cutoffTime")
    List<Payment> findPendingPaymentsBefore(@Param("cutoffTime") LocalDateTime cutoffTime);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status")
    Long countByStatus(@Param("status") Payment.PaymentStatus status);

    @Query("SELECT AVG(p.amount) FROM Payment p WHERE p.status = 'SUCCESSFUL' AND p.paymentMethod = :method")
    BigDecimal getAveragePaymentAmountByMethod(@Param("method") Payment.PaymentMethod method);

    @Query("SELECT p FROM Payment p WHERE p.amount > :amount AND p.status = 'SUCCESSFUL'")
    List<Payment> findLargePayments(@Param("amount") BigDecimal amount);

    @Query("SELECT p FROM Payment p WHERE p.bill.patient.id = :patientId ORDER BY p.paymentDate DESC")
    List<Payment> findByPatientIdOrderByDateDesc(@Param("patientId") Long patientId);

    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' AND p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findFailedPaymentsBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT DATE(p.paymentDate) as paymentDate, SUM(p.amount) as totalAmount FROM Payment p " +
           "WHERE p.status = 'SUCCESSFUL' AND p.paymentDate BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(p.paymentDate) ORDER BY paymentDate")
    List<Object[]> getDailyPaymentSummary(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
