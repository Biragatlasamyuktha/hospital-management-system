package com.hospital.controller;

import com.hospital.entity.BillItem;
import com.hospital.service.BillItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bill-items")
@CrossOrigin(origins = "http://localhost:4200")
public class BillItemController {

    @Autowired
    private BillItemService billItemService;

    @PostMapping
    public ResponseEntity<BillItem> addBillItem(@Valid @RequestBody BillItem billItem) {
        try {
            BillItem createdItem = billItemService.addBillItem(billItem);
            return new ResponseEntity<>(createdItem, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.CONFLICT);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/from-service")
    public ResponseEntity<BillItem> createBillItemFromService(
            @RequestParam Long billId,
            @RequestParam Long serviceId,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) String description) {
        try {
            BillItem createdItem = billItemService.createBillItemFromService(billId, serviceId, quantity, description);
            return new ResponseEntity<>(createdItem, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BillItem> getBillItemById(@PathVariable Long id) {
        try {
            Optional<BillItem> itemOptional = billItemService.getBillItemById(id);
            if (itemOptional.isPresent()) {
                return new ResponseEntity<>(itemOptional.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/bill/{billId}")
    public ResponseEntity<List<BillItem>> getBillItemsByBill(@PathVariable Long billId) {
        try {
            List<BillItem> items = billItemService.getBillItemsByBill(billId);
            return new ResponseEntity<>(items, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<List<BillItem>> getBillItemsByService(@PathVariable Long serviceId) {
        try {
            List<BillItem> items = billItemService.getBillItemsByService(serviceId);
            return new ResponseEntity<>(items, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<BillItem> updateBillItem(@PathVariable Long id, @Valid @RequestBody BillItem billItemDetails) {
        try {
            BillItem updatedItem = billItemService.updateBillItem(id, billItemDetails);
            return new ResponseEntity<>(updatedItem, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.CONFLICT);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteBillItem(@PathVariable Long id) {
        try {
            billItemService.deleteBillItem(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IllegalStateException e) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/bill/{billId}/total")
    public ResponseEntity<BigDecimal> getBillTotalAmount(@PathVariable Long billId) {
        try {
            BigDecimal total = billItemService.getBillTotalAmount(billId);
            return new ResponseEntity<>(total, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/bill/{billId}/count")
    public ResponseEntity<Long> getBillItemCount(@PathVariable Long billId) {
        try {
            Long count = billItemService.getBillItemCount(billId);
            return new ResponseEntity<>(count, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/bill/{billId}/discount")
    public ResponseEntity<BigDecimal> getTotalDiscountForBill(@PathVariable Long billId) {
        try {
            BigDecimal discount = billItemService.getTotalDiscountForBill(billId);
            return new ResponseEntity<>(discount, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/service-usage-statistics")
    public ResponseEntity<List<Object[]>> getServiceUsageStatistics() {
        try {
            List<Object[]> statistics = billItemService.getServiceUsageStatistics();
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
