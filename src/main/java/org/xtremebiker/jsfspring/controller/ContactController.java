package org.xtremebiker.jsfspring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.xtremebiker.jsfspring.Repository.ContactRepository;
import org.xtremebiker.jsfspring.controller.dto.ContactDTO;
import org.xtremebiker.jsfspring.view.Contact;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API Controller for Contact form operations.
 * Public POST endpoint, Admin-only GET/DELETE.
 */
@RestController
@RequestMapping("/api/v1/contact")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ContactController {

    @Autowired
    private ContactRepository contactRepository;

    /**
     * Get all contact submissions (Admin only)
     * @return List of contact submissions
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ContactDTO>> getAllContacts() {
        List<Contact> contacts = contactRepository.findAll();
        List<ContactDTO> contactDTOs = contacts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(contactDTOs);
    }

    /**
     * Get a contact submission by ID (Admin only)
     * @param id Contact ID
     * @return Contact details
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContactDTO> getContactById(@PathVariable Long id) {
        return contactRepository.findById(id)
                .map(contact -> ResponseEntity.ok(convertToDTO(contact)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Submit a contact form (public)
     * @param contactDTO Contact form data
     * @return Created contact submission
     */
    @PostMapping
    public ResponseEntity<ContactDTO> submitContact(@Valid @RequestBody ContactDTO contactDTO) {
        Contact contact = convertToEntity(contactDTO);
        Contact savedContact = contactRepository.save(contact);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedContact));
    }

    /**
     * Delete a contact submission (Admin only)
     * @param id Contact ID
     * @return No content on success
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {
        if (!contactRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        contactRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Helper methods for DTO conversion
    private ContactDTO convertToDTO(Contact contact) {
        ContactDTO dto = new ContactDTO();
        dto.setId(contact.getId());
        dto.setName(contact.getName());
        dto.setEmail(contact.getEmail());
        dto.setMessage(contact.getMessage());
        return dto;
    }

    private Contact convertToEntity(ContactDTO dto) {
        Contact contact = new Contact();
        contact.setName(dto.getName());
        contact.setEmail(dto.getEmail());
        contact.setMessage(dto.getMessage());
        return contact;
    }
}
