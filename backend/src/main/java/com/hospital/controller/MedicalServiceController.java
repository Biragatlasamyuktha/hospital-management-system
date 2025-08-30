package com.hospital.controller;

import com.hospital.entity.MedicalService;
import com.hospital.service.MedicalServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/medical-services")
@CrossOrigin(origins = "http://localhost:4200")
public class MedicalServiceController {

    @Autowired
    private MedicalServiceService medicalServiceService;

    @PostMapping
    public ResponseEntity<MedicalService> createMedicalService(@Valid @RequestBody MedicalService medicalService) {
        try {
            MedicalService createdService = medicalServiceService.createMedicalService(medicalService);
            return new ResponseEntity<>(createdService, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<List<MedicalService>> getAllMedicalServices() {
        try {
            List<MedicalService> services = medicalServiceService.getAllMedicalServices();
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<MedicalService>> getActiveMedicalServices() {
        try {
            List<MedicalService> services = medicalServiceService.getActiveMedicalServices();
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalService> getMedicalServiceById(@PathVariable Long id) {
        try {
            Optional<MedicalService> serviceOptional = medicalServiceService.getMedicalServiceById(id);
            if (serviceOptional.isPresent()) {
                return new ResponseEntity<>(serviceOptional.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/code/{serviceCode}")
    public ResponseEntity<MedicalService> getMedicalServiceByCode(@PathVariable String serviceCode) {
        try {
            Optional<MedicalService> serviceOptional = medicalServiceService.getMedicalServiceByCode(serviceCode);
            if (serviceOptional.isPresent()) {
                return new ResponseEntity<>(serviceOptional.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<MedicalService>> getMedicalServicesByCategory(@PathVariable MedicalService.ServiceCategory category) {
        try {
            List<MedicalService> services = medicalServiceService.getMedicalServicesByCategory(category);
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<MedicalService>> searchMedicalServices(@RequestParam String searchTerm) {
        try {
            List<MedicalService> services = medicalServiceService.searchMedicalServices(searchTerm);
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<MedicalService>> getMedicalServicesByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        try {
            List<MedicalService> services = medicalServiceService.getMedicalServicesByPriceRange(minPrice, maxPrice);
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalService> updateMedicalService(@PathVariable Long id, @Valid @RequestBody MedicalService serviceDetails) {
        try {
            MedicalService updatedService = medicalServiceService.updateMedicalService(id, serviceDetails);
            return new ResponseEntity<>(updatedService, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<String> activateMedicalService(@PathVariable Long id) {
        try {
            medicalServiceService.activateMedicalService(id);
            return new ResponseEntity<>("Medical service activated successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Medical service not found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Error activating medical service: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateMedicalService(@PathVariable Long id) {
        try {
            medicalServiceService.deactivateMedicalService(id);
            return new ResponseEntity<>("Medical service deactivated successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Medical service not found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Error deactivating medical service: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteMedicalService(@PathVariable Long id) {
        try {
            medicalServiceService.deleteMedicalService(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/statistics/category-count")
    public ResponseEntity<List<Object[]>> getServiceCountByCategory() {
        try {
            List<Object[]> statistics = medicalServiceService.getServiceCountByCategory();
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/statistics/average-price/{category}")
    public ResponseEntity<BigDecimal> getAveragePriceByCategory(@PathVariable MedicalService.ServiceCategory category) {
        try {
            BigDecimal averagePrice = medicalServiceService.getAveragePriceByCategory(category);
            return new ResponseEntity<>(averagePrice, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/price-above/{price}")
    public ResponseEntity<List<MedicalService>> getServicesAbovePrice(@PathVariable BigDecimal price) {
        try {
            List<MedicalService> services = medicalServiceService.getServicesAbovePrice(price);
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/price-below/{price}")
    public ResponseEntity<List<MedicalService>> getServicesBelowPrice(@PathVariable BigDecimal price) {
        try {
            List<MedicalService> services = medicalServiceService.getServicesBelowPrice(price);
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/sorted/price-asc")
    public ResponseEntity<List<MedicalService>> getServicesByPriceAscending() {
        try {
            List<MedicalService> services = medicalServiceService.getServicesByPriceAscending();
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/sorted/price-desc")
    public ResponseEntity<List<MedicalService>> getServicesByPriceDescending() {
        try {
            List<MedicalService> services = medicalServiceService.getServicesByPriceDescending();
            return new ResponseEntity<>(services, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/count/active")
    public ResponseEntity<Long> getActiveServiceCount() {
        try {
            Long count = medicalServiceService.getActiveServiceCount();
            return new ResponseEntity<>(count, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/count/inactive")
    public ResponseEntity<Long> getInactiveServiceCount() {
        try {
            Long count = medicalServiceService.getInactiveServiceCount();
            return new ResponseEntity<>(count, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}/price")
    public ResponseEntity<MedicalService> updateServicePrice(@PathVariable Long id, @RequestParam BigDecimal newPrice) {
        try {
            MedicalService updatedService = medicalServiceService.updateServicePrice(id, newPrice);
            return new ResponseEntity<>(updatedService, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/bulk-update-prices/{category}")
    public ResponseEntity<List<MedicalService>> bulkUpdatePrices(
            @PathVariable MedicalService.ServiceCategory category,
            @RequestParam BigDecimal multiplier) {
        try {
            List<MedicalService> updatedServices = medicalServiceService.bulkUpdatePrices(category, multiplier);
            return new ResponseEntity<>(updatedServices, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
