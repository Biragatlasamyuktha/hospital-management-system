package com.hospital.repository;

import com.hospital.entity.BillItem;
import com.hospital.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BillItemRepository extends JpaRepository<BillItem, Long> {

    List<BillItem> findByBill(Bill bill);

    List<BillItem> findByBillId(Long billId);

    @Query("SELECT bi FROM BillItem bi WHERE bi.service.id = :serviceId")
    List<BillItem> findByServiceId(@Param("serviceId") Long serviceId);

    @Query("SELECT bi FROM BillItem bi WHERE bi.bill.id = :billId ORDER BY bi.id")
    List<BillItem> findByBillIdOrderById(@Param("billId") Long billId);

    @Query("SELECT SUM((bi.unitPrice * bi.quantity) + COALESCE(bi.taxAmount, 0) - COALESCE(bi.discountAmount, 0)) FROM BillItem bi WHERE bi.bill.id = :billId")
    BigDecimal getTotalAmountByBillId(@Param("billId") Long billId);

    @Query("SELECT COUNT(bi) FROM BillItem bi WHERE bi.bill.id = :billId")
    Long countByBillId(@Param("billId") Long billId);

    @Query("SELECT bi FROM BillItem bi WHERE bi.unitPrice > :price")
    List<BillItem> findItemsAbovePrice(@Param("price") BigDecimal price);

    @Query("SELECT bi.service.id, SUM(bi.quantity) FROM BillItem bi GROUP BY bi.service.id")
    List<Object[]> getServiceUsageStatistics();

    @Query("SELECT bi FROM BillItem bi WHERE bi.discountAmount > :discountAmount")
    List<BillItem> findItemsWithDiscountAbove(@Param("discountAmount") BigDecimal discountAmount);

    @Query("SELECT SUM(bi.discountAmount) FROM BillItem bi WHERE bi.bill.id = :billId")
    BigDecimal getTotalDiscountByBillId(@Param("billId") Long billId);

    @Query("SELECT AVG(bi.unitPrice) FROM BillItem bi WHERE bi.service.id = :serviceId")
    BigDecimal getAveragePriceByServiceId(@Param("serviceId") Long serviceId);

    void deleteByBillId(Long billId);
}
