package com.hospital.service;

import com.hospital.entity.MedicalService;
import com.hospital.repository.MedicalServiceRepository;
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
public class MedicalServiceService {

    @Autowired
    private MedicalServiceRepository medicalServiceRepository;

    public MedicalService createMedicalService(MedicalService medicalService) {
        // Generate service code if not provided
        if (medicalService.getServiceCode() == null || medicalService.getServiceCode().isEmpty()) {
            medicalService.setServiceCode(generateServiceCode(medicalService.getCategory()));
        }

        // Set default values
        if (medicalService.getActive() == null) {
            medicalService.setActive(true);
        }
        
        if (medicalService.getTaxRate() == null) {
            medicalService.setTaxRate(BigDecimal.ZERO);
        }

        return medicalServiceRepository.save(medicalService);
    }

    @Transactional(readOnly = true)
    public Optional<MedicalService> getMedicalServiceById(Long id) {
        return medicalServiceRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<MedicalService> getMedicalServiceByCode(String serviceCode) {
        return medicalServiceRepository.findByServiceCode(serviceCode);
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getAllMedicalServices() {
        return medicalServiceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getActiveMedicalServices() {
        return medicalServiceRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getMedicalServicesByCategory(MedicalService.ServiceCategory category) {
        return medicalServiceRepository.findActiveByCategoryOrderByName(category);
    }

    @Transactional(readOnly = true)
    public List<MedicalService> searchMedicalServices(String searchTerm) {
        return medicalServiceRepository.searchByNameOrDescription(searchTerm);
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getMedicalServicesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return medicalServiceRepository.findByPriceRange(minPrice, maxPrice);
    }

    public MedicalService updateMedicalService(Long id, MedicalService serviceDetails) {
        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(id);
        if (!serviceOptional.isPresent()) {
            throw new IllegalArgumentException("Medical service not found with id: " + id);
        }

        MedicalService medicalService = serviceOptional.get();
        
        // Update fields
        if (serviceDetails.getServiceName() != null) {
            medicalService.setServiceName(serviceDetails.getServiceName());
        }
        if (serviceDetails.getDescription() != null) {
            medicalService.setDescription(serviceDetails.getDescription());
        }
        if (serviceDetails.getPrice() != null) {
            medicalService.setPrice(serviceDetails.getPrice());
        }
        if (serviceDetails.getCategory() != null) {
            medicalService.setCategory(serviceDetails.getCategory());
        }
        if (serviceDetails.getTaxRate() != null) {
            medicalService.setTaxRate(serviceDetails.getTaxRate());
        }
        if (serviceDetails.getActive() != null) {
            medicalService.setActive(serviceDetails.getActive());
        }

        medicalService.setUpdatedAt(LocalDateTime.now());
        return medicalServiceRepository.save(medicalService);
    }

    public void activateMedicalService(Long id) {
        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(id);
        if (serviceOptional.isPresent()) {
            MedicalService medicalService = serviceOptional.get();
            medicalService.setActive(true);
            medicalService.setUpdatedAt(LocalDateTime.now());
            medicalServiceRepository.save(medicalService);
        } else {
            throw new IllegalArgumentException("Medical service not found with id: " + id);
        }
    }

    public void deactivateMedicalService(Long id) {
        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(id);
        if (serviceOptional.isPresent()) {
            MedicalService medicalService = serviceOptional.get();
            medicalService.setActive(false);
            medicalService.setUpdatedAt(LocalDateTime.now());
            medicalServiceRepository.save(medicalService);
        } else {
            throw new IllegalArgumentException("Medical service not found with id: " + id);
        }
    }

    public void deleteMedicalService(Long id) {
        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(id);
        if (serviceOptional.isPresent()) {
            // In a real application, you might want to check if the service is being used in any bills
            // For now, we'll just delete it
            medicalServiceRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Medical service not found with id: " + id);
        }
    }

    @Transactional(readOnly = true)
    public List<Object[]> getServiceCountByCategory() {
        return medicalServiceRepository.getServiceCountByCategory();
    }

    @Transactional(readOnly = true)
    public BigDecimal getAveragePriceByCategory(MedicalService.ServiceCategory category) {
        BigDecimal average = medicalServiceRepository.getAveragePriceByCategory(category);
        return average != null ? average : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getServicesAbovePrice(BigDecimal price) {
        return medicalServiceRepository.findActiveServicesAbovePrice(price);
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getServicesBelowPrice(BigDecimal price) {
        return medicalServiceRepository.findActiveServicesBelowPrice(price);
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getServicesByPriceAscending() {
        return medicalServiceRepository.findActiveServicesOrderByPriceAsc();
    }

    @Transactional(readOnly = true)
    public List<MedicalService> getServicesByPriceDescending() {
        return medicalServiceRepository.findActiveServicesOrderByPriceDesc();
    }

    @Transactional(readOnly = true)
    public Long getActiveServiceCount() {
        return medicalServiceRepository.countByActiveStatus(true);
    }

    @Transactional(readOnly = true)
    public Long getInactiveServiceCount() {
        return medicalServiceRepository.countByActiveStatus(false);
    }

    public MedicalService updateServicePrice(Long id, BigDecimal newPrice) {
        Optional<MedicalService> serviceOptional = medicalServiceRepository.findById(id);
        if (!serviceOptional.isPresent()) {
            throw new IllegalArgumentException("Medical service not found with id: " + id);
        }

        MedicalService medicalService = serviceOptional.get();
        medicalService.setPrice(newPrice);
        medicalService.setUpdatedAt(LocalDateTime.now());
        
        return medicalServiceRepository.save(medicalService);
    }

    public List<MedicalService> bulkUpdatePrices(MedicalService.ServiceCategory category, BigDecimal multiplier) {
        List<MedicalService> services = medicalServiceRepository.findActiveByCategoryOrderByName(category);
        
        for (MedicalService service : services) {
            BigDecimal newPrice = service.getPrice().multiply(multiplier);
            service.setPrice(newPrice);
            service.setUpdatedAt(LocalDateTime.now());
        }
        
        return medicalServiceRepository.saveAll(services);
    }

    private String generateServiceCode(MedicalService.ServiceCategory category) {
        String prefix = getCategoryPrefix(category);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8); // Last 5 digits
        String random = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return prefix + "-" + timestamp + "-" + random;
    }

    private String getCategoryPrefix(MedicalService.ServiceCategory category) {
        switch (category) {
            case CONSULTATION:
                return "CONS";
            case DIAGNOSTIC:
                return "DIAG";
            case THERAPEUTIC:
                return "THER";
            case SURGICAL:
                return "SURG";
            case EMERGENCY:
                return "EMER";
            case PREVENTIVE:
                return "PREV";
            case REHABILITATION:
                return "REHAB";
            case PHARMACY:
                return "PHAR";
            case LABORATORY:
                return "LAB";
            case RADIOLOGY:
                return "RAD";
            default:
                return "MISC";
        }
    }
}
