package com.hospital.service;

import com.hospital.entity.BillItem;
import com.hospital.entity.Bill;
import com.hospital.entity.MedicalService;
import com.hospital.repository.BillItemRepository;
import com.hospital.repository.BillRepository;
import com.hospital.repository.MedicalServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BillItemService {

    @Autowired
    private BillItemRepository billItemRepository;

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private MedicalServiceRepository medicalServiceRepository;

    public BillItem addBillItem(BillItem billItem) {
        // Validate bill exists
        Optional<Bill> billOptional = billRepository.findById(billItem.getBill().getId());
        if (!billOptional.isPresent()) {
            throw new IllegalArgumentException("Bill not found with id: " + billItem.getBill().getId());
        }

        Bill bill = billOptional.get();
        
        // Can only add items to draft bills
        if (bill.getStatus() != Bill.BillStatus.DRAFT) {
            throw new IllegalStateException("Cannot add items to finalized bill");
        }

        // Validate medical service exists
        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(billItem.getService().getId());
        if (!serviceOptional.isPresent()) {
            throw new IllegalArgumentException("Medical service not found with id: " + billItem.getService().getId());
        }

        MedicalService medicalService = serviceOptional.get();
        
        // Set unit price from medical service if not provided
        if (billItem.getUnitPrice() == null) {
            billItem.setUnitPrice(medicalService.getPrice());
        }

        // Set default quantity if not provided
        if (billItem.getQuantity() == null) {
            billItem.setQuantity(1);
        }

        // Initialize discount if not provided
        if (billItem.getDiscountAmount() == null) {
            billItem.setDiscountAmount(BigDecimal.ZERO);
        }

        // The entity already calculates total amount via getTotalAmount() method

        BillItem savedItem = billItemRepository.save(billItem);

        // Update bill totals
        updateBillTotals(bill.getId());

        return savedItem;
    }

    @Transactional(readOnly = true)
    public Optional<BillItem> getBillItemById(Long id) {
        return billItemRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<BillItem> getBillItemsByBill(Long billId) {
        return billItemRepository.findByBillIdOrderById(billId);
    }

    public BillItem updateBillItem(Long id, BillItem billItemDetails) {
        Optional<BillItem> billItemOptional = billItemRepository.findById(id);
        if (!billItemOptional.isPresent()) {
            throw new IllegalArgumentException("Bill item not found with id: " + id);
        }

        BillItem billItem = billItemOptional.get();
        
        // Check if bill is still in draft status
        if (billItem.getBill().getStatus() != Bill.BillStatus.DRAFT) {
            throw new IllegalStateException("Cannot modify items of finalized bill");
        }

        // Update fields
        if (billItemDetails.getQuantity() != null) {
            billItem.setQuantity(billItemDetails.getQuantity());
        }
        if (billItemDetails.getUnitPrice() != null) {
            billItem.setUnitPrice(billItemDetails.getUnitPrice());
        }
        if (billItemDetails.getDiscountAmount() != null) {
            billItem.setDiscountAmount(billItemDetails.getDiscountAmount());
        }
        if (billItemDetails.getDescription() != null) {
            billItem.setDescription(billItemDetails.getDescription());
        }

        // Recalculate total - entity already handles this
        billItem.setUpdatedAt(LocalDateTime.now());

        BillItem savedItem = billItemRepository.save(billItem);

        // Update bill totals
        updateBillTotals(billItem.getBill().getId());

        return savedItem;
    }

    public void deleteBillItem(Long id) {
        Optional<BillItem> billItemOptional = billItemRepository.findById(id);
        if (!billItemOptional.isPresent()) {
            throw new IllegalArgumentException("Bill item not found with id: " + id);
        }

        BillItem billItem = billItemOptional.get();
        
        // Check if bill is still in draft status
        if (billItem.getBill().getStatus() != Bill.BillStatus.DRAFT) {
            throw new IllegalStateException("Cannot delete items from finalized bill");
        }

        Long billId = billItem.getBill().getId();
        billItemRepository.deleteById(id);

        // Update bill totals
        updateBillTotals(billId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getBillTotalAmount(Long billId) {
        BigDecimal total = billItemRepository.getTotalAmountByBillId(billId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public Long getBillItemCount(Long billId) {
        return billItemRepository.countByBillId(billId);
    }

    @Transactional(readOnly = true)
    public List<BillItem> getBillItemsByService(Long serviceId) {
        return billItemRepository.findByServiceId(serviceId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalDiscountForBill(Long billId) {
        BigDecimal discount = billItemRepository.getTotalDiscountByBillId(billId);
        return discount != null ? discount : BigDecimal.ZERO;
    }

    private void updateBillTotals(Long billId) {
        Optional<Bill> billOptional = billRepository.findById(billId);
        if (billOptional.isPresent()) {
            Bill bill = billOptional.get();
            
            // Calculate subtotal from all bill items
            BigDecimal subtotal = getBillTotalAmount(billId);
            bill.setSubtotalAmount(subtotal);
            
            // Recalculate total (applies taxes and discounts)
            bill.calculateTotalAmount();
            bill.setUpdatedAt(LocalDateTime.now());
            
            billRepository.save(bill);
        }
    }

    public BillItem createBillItemFromService(Long billId, Long serviceId, Integer quantity, String description) {
        Optional<Bill> billOptional = billRepository.findById(billId);
        if (!billOptional.isPresent()) {
            throw new IllegalArgumentException("Bill not found with id: " + billId);
        }

        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(serviceId);
        if (!serviceOptional.isPresent()) {
            throw new IllegalArgumentException("Medical service not found with id: " + serviceId);
        }

        Bill bill = billOptional.get();
        MedicalService medicalService = serviceOptional.get();

        BillItem billItem = new BillItem();
        billItem.setBill(bill);
        billItem.setService(medicalService);
        billItem.setQuantity(quantity != null ? quantity : 1);
        billItem.setUnitPrice(medicalService.getPrice());
        billItem.setDiscountAmount(BigDecimal.ZERO);
        billItem.setDescription(description != null ? description : medicalService.getServiceName());

        return addBillItem(billItem);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getServiceUsageStatistics() {
        return billItemRepository.getServiceUsageStatistics();
    }
}
