package com.hospital.service;

import com.hospital.entity.Bill;
import com.hospital.entity.BillItem;
import com.hospital.entity.Patient;
import com.hospital.repository.BillRepository;
import com.hospital.repository.BillItemRepository;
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
public class BillService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private BillItemRepository billItemRepository;

    @Autowired
    private PatientService patientService;

    @Autowired
    private NotificationService notificationService;

    public Bill createBill(Bill bill) {
        // Generate bill number if not provided
        if (bill.getBillNumber() == null || bill.getBillNumber().isEmpty()) {
            bill.setBillNumber(generateBillNumber());
        }

        // Set default values
        if (bill.getBillDate() == null) {
            bill.setBillDate(LocalDateTime.now());
        }
        
        if (bill.getStatus() == null) {
            bill.setStatus(Bill.BillStatus.DRAFT);
        }

        if (bill.getType() == null) {
            bill.setType(Bill.BillType.GENERAL);
        }

        // Initialize amounts
        bill.setPaidAmount(BigDecimal.ZERO);

        Bill savedBill = billRepository.save(bill);

        // Send notification
        try {
            notificationService.sendNotification("bill.created", 
                "New bill created: " + savedBill.getBillNumber() + " for patient: " + 
                savedBill.getPatient().getFirstName() + " " + savedBill.getPatient().getLastName());
        } catch (Exception e) {
            // Log notification failure but don't fail the transaction
            System.err.println("Failed to send bill creation notification: " + e.getMessage());
        }

        return savedBill;
    }

    @Transactional(readOnly = true)
    public Optional<Bill> getBillById(Long id) {
        return billRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Bill> getBillByBillNumber(String billNumber) {
        return billRepository.findByBillNumber(billNumber);
    }

    @Transactional(readOnly = true)
    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Bill> getBillsByPatient(Long patientId) {
        return billRepository.findByPatientId(patientId);
    }

    @Transactional(readOnly = true)
    public List<Bill> getBillsByStatus(Bill.BillStatus status) {
        return billRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Bill> getOverdueBills() {
        return billRepository.findOverdueBills(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<Bill> getUnpaidBillsByPatient(Long patientId) {
        return billRepository.findUnpaidBillsByPatient(patientId);
    }

    public Bill updateBill(Long id, Bill billDetails) {
        Optional<Bill> billOptional = billRepository.findById(id);
        if (billOptional.isPresent()) {
            Bill bill = billOptional.get();
            
            // Update fields
            if (billDetails.getDescription() != null) {
                bill.setDescription(billDetails.getDescription());
            }
            if (billDetails.getDueDate() != null) {
                bill.setDueDate(billDetails.getDueDate());
            }
            if (billDetails.getType() != null) {
                bill.setType(billDetails.getType());
            }
            if (billDetails.getInsuranceClaimNumber() != null) {
                bill.setInsuranceClaimNumber(billDetails.getInsuranceClaimNumber());
            }
            if (billDetails.getNotes() != null) {
                bill.setNotes(billDetails.getNotes());
            }

            bill.setUpdatedAt(LocalDateTime.now());
            return billRepository.save(bill);
        }
        throw new RuntimeException("Bill not found with id: " + id);
    }

    public Bill finalizeBill(Long billId) {
        Optional<Bill> billOptional = billRepository.findById(billId);
        if (billOptional.isPresent()) {
            Bill bill = billOptional.get();
            
            // Calculate total from bill items
            List<BillItem> items = billItemRepository.findByBillId(billId);
            BigDecimal total = items.stream()
                .map(BillItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            bill.setSubtotalAmount(total);
            bill.calculateTotalAmount(); // This will apply taxes and discounts
            bill.setStatus(Bill.BillStatus.PENDING);
            
            if (bill.getDueDate() == null) {
                bill.setDueDate(LocalDateTime.now().plusDays(30)); // Default 30 days
            }

            Bill savedBill = billRepository.save(bill);

            // Send notification
            try {
                notificationService.sendNotification("bill.finalized", 
                    "Bill finalized: " + savedBill.getBillNumber() + " - Amount: $" + 
                    savedBill.getTotalAmount() + " - Due: " + savedBill.getDueDate().toLocalDate());
            } catch (Exception e) {
                System.err.println("Failed to send bill finalization notification: " + e.getMessage());
            }

            return savedBill;
        }
        throw new RuntimeException("Bill not found with id: " + billId);
    }

    public void deleteBill(Long id) {
        Optional<Bill> billOptional = billRepository.findById(id);
        if (billOptional.isPresent()) {
            Bill bill = billOptional.get();
            
            // Can only delete draft bills or bills with no payments
            if (bill.getStatus() != Bill.BillStatus.DRAFT && bill.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
                throw new RuntimeException("Cannot delete bill with payments. Bill ID: " + id);
            }
            
            billRepository.deleteById(id);
        } else {
            throw new RuntimeException("Bill not found with id: " + id);
        }
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal revenue = billRepository.getTotalRevenueBetweenDates(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalOutstandingAmount() {
        BigDecimal outstanding = billRepository.getTotalOutstandingAmount();
        return outstanding != null ? outstanding : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Bill> searchBills(String searchTerm) {
        return billRepository.searchBills(searchTerm);
    }

    public void markOverdueBills() {
        List<Bill> overdueBills = billRepository.findOverdueBills(LocalDateTime.now());
        for (Bill bill : overdueBills) {
            if (bill.getStatus() != Bill.BillStatus.OVERDUE) {
                bill.setStatus(Bill.BillStatus.OVERDUE);
                billRepository.save(bill);
                
                // Send overdue notification
                try {
                    notificationService.sendNotification("bill.overdue", 
                        "Bill overdue: " + bill.getBillNumber() + " - Patient: " + 
                        bill.getPatient().getFirstName() + " " + bill.getPatient().getLastName() + 
                        " - Amount: $" + bill.getTotalAmount());
                } catch (Exception e) {
                    System.err.println("Failed to send overdue notification: " + e.getMessage());
                }
            }
        }
    }

    private String generateBillNumber() {
        String prefix = "BILL-";
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + timestamp + "-" + random;
    }

    public Bill addPaymentToBill(Long billId, BigDecimal paymentAmount) {
        Optional<Bill> billOptional = billRepository.findById(billId);
        if (billOptional.isPresent()) {
            Bill bill = billOptional.get();
            
            BigDecimal newPaidAmount = bill.getPaidAmount().add(paymentAmount);
            bill.setPaidAmount(newPaidAmount);
            
            // Update status based on payment
            if (newPaidAmount.compareTo(bill.getTotalAmount()) >= 0) {
                bill.setStatus(Bill.BillStatus.PAID);
            } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
                bill.setStatus(Bill.BillStatus.PARTIALLY_PAID);
            }
            
            bill.setUpdatedAt(LocalDateTime.now());
            return billRepository.save(bill);
        }
        throw new RuntimeException("Bill not found with id: " + billId);
    }
}
