package org.xtremebiker.jsfspring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.xtremebiker.jsfspring.Service.AdvertisementsService;
import org.xtremebiker.jsfspring.controller.dto.AdvertisementDTO;
import org.xtremebiker.jsfspring.view.Advertisements;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API Controller for Advertisement management operations.
 * Public GET endpoints, Admin-only POST/PUT/DELETE.
 */
@RestController
@RequestMapping("/api/v1/advertisements")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdvertisementController {

    @Autowired
    private AdvertisementsService advertisementsService;

    /**
     * Get all advertisements with pagination support (public)
     * @param pageable Pagination parameters
     * @return Page of advertisements
     */
    @GetMapping
    public ResponseEntity<Page<AdvertisementDTO>> getAllAdvertisements(Pageable pageable) {
        List<Advertisements> ads = advertisementsService.findAllAdvertisements();
        List<AdvertisementDTO> adDTOs = ads.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), adDTOs.size());
        
        if (start > adDTOs.size()) {
            return ResponseEntity.ok(new PageImpl<>(List.of(), pageable, adDTOs.size()));
        }
        
        Page<AdvertisementDTO> page = new PageImpl<>(
                adDTOs.subList(start, end),
                pageable,
                adDTOs.size()
        );
        
        return ResponseEntity.ok(page);
    }

    /**
     * Get recent advertisements for home page (public)
     * @param limit Number of advertisements to return (default 6)
     * @return List of recent advertisements
     */
    @GetMapping("/recent")
    public ResponseEntity<List<AdvertisementDTO>> getRecentAdvertisements(
            @RequestParam(defaultValue = "6") int limit) {
        List<Advertisements> ads = advertisementsService.findAllAdvertisements();
        
        // Sort by date descending and limit
        List<AdvertisementDTO> adDTOs = ads.stream()
                .sorted((a1, a2) -> a2.getDatePosted().compareTo(a1.getDatePosted()))
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(adDTOs);
    }

    /**
     * Get an advertisement by ID (public)
     * @param id Advertisement ID
     * @return Advertisement details
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdvertisementDTO> getAdvertisementById(@PathVariable Long id) {
        Advertisements ad = advertisementsService.findAdvertisementById(id);
        if (ad == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDTO(ad));
    }

    /**
     * Create a new advertisement (Admin only)
     * @param adDTO Advertisement data
     * @return Created advertisement
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdvertisementDTO> createAdvertisement(
            @Valid @RequestBody AdvertisementDTO adDTO) {
        Advertisements ad = convertToEntity(adDTO);
        // LocalDate is set in constructor automatically
        advertisementsService.saveAdvertisement(ad);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(ad));
    }

    /**
     * Update an existing advertisement (Admin only)
     * @param id Advertisement ID
     * @param adDTO Updated advertisement data
     * @return Updated advertisement
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdvertisementDTO> updateAdvertisement(
            @PathVariable Long id,
            @Valid @RequestBody AdvertisementDTO adDTO) {
        Advertisements existingAd = advertisementsService.findAdvertisementById(id);
        if (existingAd == null) {
            return ResponseEntity.notFound().build();
        }
        
        existingAd.setTitle(adDTO.getTitle());
        existingAd.setDescription(adDTO.getDescription());
        // Keep original date posted
        
        advertisementsService.saveAdvertisement(existingAd);
        return ResponseEntity.ok(convertToDTO(existingAd));
    }

    /**
     * Delete an advertisement (Admin only)
     * @param id Advertisement ID
     * @return No content on success
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAdvertisement(@PathVariable Long id) {
        Advertisements existingAd = advertisementsService.findAdvertisementById(id);
        if (existingAd == null) {
            return ResponseEntity.notFound().build();
        }
        advertisementsService.deleteAdvertisementById(id);
        return ResponseEntity.noContent().build();
    }

    // Helper methods for DTO conversion
    private AdvertisementDTO convertToDTO(Advertisements ad) {
        AdvertisementDTO dto = new AdvertisementDTO();
        dto.setId(ad.getId());
        dto.setTitle(ad.getTitle());
        dto.setDescription(ad.getDescription());
        dto.setDatePosted(ad.getDatePosted());
        return dto;
    }

    private Advertisements convertToEntity(AdvertisementDTO dto) {
        Advertisements ad = new Advertisements();
        ad.setTitle(dto.getTitle());
        ad.setDescription(dto.getDescription());
        return ad;
    }
}
