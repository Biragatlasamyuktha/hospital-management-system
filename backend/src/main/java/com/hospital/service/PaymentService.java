package com.hospital.service;

import com.hospital.entity.Payment;
import com.hospital.entity.Bill;
import com.hospital.repository.PaymentRepository;
import com.hospital.repository.BillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private BillService billService;

    @Autowired
    private NotificationService notificationService;

    public Payment processPayment(Payment payment) {
        // Validate bill exists
        Optional<Bill> billOptional = billRepository.findById(payment.getBill().getId());
        if (!billOptional.isPresent()) {
            throw new IllegalArgumentException("Bill not found with id: " + payment.getBill().getId());
        }

        Bill bill = billOptional.get();
        
        // Validate payment amount
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        // Check if bill is payable
        if (bill.getStatus() == Bill.BillStatus.PAID) {
            throw new IllegalStateException("Bill is already fully paid");
        }

        // Calculate remaining balance
        BigDecimal remainingBalance = bill.getTotalAmount().subtract(bill.getPaidAmount());
        if (payment.getAmount().compareTo(remainingBalance) > 0) {
            throw new IllegalArgumentException("Payment amount exceeds remaining balance");
        }

        // Generate transaction ID if not provided
        if (payment.getTransactionId() == null || payment.getTransactionId().isEmpty()) {
            payment.setTransactionId(generateTransactionId());
        }

        // Set default values
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }
        
        if (payment.getStatus() == null) {
            payment.setStatus(Payment.PaymentStatus.PENDING);
        }

        // Save payment
        Payment savedPayment = paymentRepository.save(payment);

        // Process payment based on method
        try {
            boolean paymentSuccessful = processPaymentByMethod(savedPayment);
            
            if (paymentSuccessful) {
                savedPayment.setStatus(Payment.PaymentStatus.COMPLETED);
                savedPayment.setUpdatedAt(LocalDateTime.now());
                
                // Update bill paid amount
                billService.addPaymentToBill(bill.getId(), payment.getAmount());
                
                // Send success notification
                notificationService.sendNotification("payment.successful", 
                    "Payment successful: $" + payment.getAmount() + " for bill " + bill.getBillNumber() + 
                    " - Patient: " + bill.getPatient().getFirstName() + " " + bill.getPatient().getLastName());
                
            } else {
                savedPayment.setStatus(Payment.PaymentStatus.FAILED);
                savedPayment.setNotes((savedPayment.getNotes() != null ? savedPayment.getNotes() + "\n" : "") + "Payment processing failed");
                
                // Send failure notification
                notificationService.sendNotification("payment.failed", 
                    "Payment failed: $" + payment.getAmount() + " for bill " + bill.getBillNumber());
            }
            
        } catch (Exception e) {
            savedPayment.setStatus(Payment.PaymentStatus.FAILED);
            savedPayment.setNotes((savedPayment.getNotes() != null ? savedPayment.getNotes() + "\n" : "") + e.getMessage());
        }

        return paymentRepository.save(savedPayment);
    }

    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentByTransactionId(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByBill(Long billId) {
        return paymentRepository.findByBillIdOrderByDateDesc(billId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByPatient(Long patientId) {
        return paymentRepository.findByPatientIdOrderByDateDesc(patientId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByStatus(Payment.PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByMethod(Payment.PaymentMethod method) {
        return paymentRepository.findByPaymentMethod(method);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRepository.findByPaymentDateBetween(startDate, endDate);
    }

    public Payment refundPayment(Long paymentId, String reason) {
        Optional<Payment> paymentOptional = paymentRepository.findById(paymentId);
        if (!paymentOptional.isPresent()) {
            throw new IllegalArgumentException("Payment not found with id: " + paymentId);
        }

        Payment payment = paymentOptional.get();
        
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Can only refund successful payments");
        }

        if (payment.getStatus() == Payment.PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Payment is already refunded");
        }

        // Create refund payment record
        Payment refundPayment = new Payment();
        refundPayment.setBill(payment.getBill());
        refundPayment.setAmount(payment.getAmount().negate()); // Negative amount for refund
        refundPayment.setPaymentMethod(payment.getPaymentMethod());
        refundPayment.setPaymentDate(LocalDateTime.now());
        refundPayment.setStatus(Payment.PaymentStatus.COMPLETED);
        refundPayment.setTransactionId(generateTransactionId());
        refundPayment.setNotes("Refund for payment ID: " + paymentId + ". Reason: " + reason);
        refundPayment.setUpdatedAt(LocalDateTime.now());

        Payment savedRefund = paymentRepository.save(refundPayment);

        // Update original payment status
        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setNotes((payment.getNotes() != null ? payment.getNotes() + "\n" : "") + 
                        "Refunded on " + LocalDateTime.now() + ". Reason: " + reason);
        paymentRepository.save(payment);

        // Update bill paid amount (subtract refund)
        billService.addPaymentToBill(payment.getBill().getId(), payment.getAmount().negate());

        // Send refund notification
        try {
            Bill bill = payment.getBill();
            notificationService.sendNotification("payment.refunded", 
                "Payment refunded: $" + payment.getAmount() + " for bill " + bill.getBillNumber() + 
                " - Reason: " + reason);
        } catch (Exception e) {
            System.err.println("Failed to send refund notification: " + e.getMessage());
        }

        return savedRefund;
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalPayments(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = paymentRepository.getTotalPaymentsBetweenDates(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalPaidAmountForBill(Long billId) {
        BigDecimal total = paymentRepository.getTotalPaidAmountByBillId(billId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Object[]> getPaymentMethodStatistics() {
        return paymentRepository.getPaymentMethodStatistics();
    }

    @Transactional(readOnly = true)
    public List<Payment> getFailedPayments(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRepository.findFailedPaymentsBetweenDates(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getDailyPaymentSummary(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRepository.getDailyPaymentSummary(startDate, endDate);
    }

    public void retryFailedPayment(Long paymentId) {
        Optional<Payment> paymentOptional = paymentRepository.findById(paymentId);
        if (!paymentOptional.isPresent()) {
            throw new IllegalArgumentException("Payment not found with id: " + paymentId);
        }

        Payment payment = paymentOptional.get();
        
        if (payment.getStatus() != Payment.PaymentStatus.FAILED) {
            throw new IllegalStateException("Can only retry failed payments");
        }

        payment.setStatus(Payment.PaymentStatus.PENDING);
        payment.setNotes((payment.getNotes() != null ? payment.getNotes() + "\n" : "") + "Payment retry initiated");
        
        // Try to process again
        processPayment(payment);
    }

    private boolean processPaymentByMethod(Payment payment) {
        // This is a mock implementation
        // In a real application, you would integrate with actual payment processors
        
        switch (payment.getPaymentMethod()) {
            case CREDIT_CARD:
                return processCreditCardPayment(payment);
            case DEBIT_CARD:
                return processDebitCardPayment(payment);
            case CASH:
                return processCashPayment(payment);
            case CHECK:
                return processCheckPayment(payment);
            case BANK_TRANSFER:
                return processBankTransferPayment(payment);
            case INSURANCE:
                return processInsurancePayment(payment);
            default:
                return false;
        }
    }

    private boolean processCreditCardPayment(Payment payment) {
        // Mock credit card processing
        // In reality, integrate with payment gateway like Stripe, PayPal, etc.
        return Math.random() > 0.1; // 90% success rate
    }

    private boolean processDebitCardPayment(Payment payment) {
        // Mock debit card processing
        return Math.random() > 0.05; // 95% success rate
    }

    private boolean processCashPayment(Payment payment) {
        // Cash payments are typically always successful when recorded
        return true;
    }

    private boolean processCheckPayment(Payment payment) {
        // Mock check processing
        return Math.random() > 0.15; // 85% success rate
    }

    private boolean processBankTransferPayment(Payment payment) {
        // Mock bank transfer processing
        return Math.random() > 0.08; // 92% success rate
    }

    private boolean processInsurancePayment(Payment payment) {
        // Mock insurance payment processing
        return Math.random() > 0.2; // 80% success rate
    }

    private String generateTransactionId() {
        String prefix = "TXN-";
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + timestamp + "-" + random;
    }
}
