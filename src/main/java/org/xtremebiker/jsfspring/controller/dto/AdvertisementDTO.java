package org.xtremebiker.jsfspring.controller.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Data Transfer Object for Advertisements entity.
 * Maps to Advertisements entity with fields: id (Long), title, description, datePosted
 */
public class AdvertisementDTO {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private LocalDate datePosted;

    // Constructors
    public AdvertisementDTO() {
    }

    public AdvertisementDTO(Long id, String title, String description, LocalDate datePosted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.datePosted = datePosted;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDatePosted() {
        return datePosted;
    }

    public void setDatePosted(LocalDate datePosted) {
        this.datePosted = datePosted;
    }
}
