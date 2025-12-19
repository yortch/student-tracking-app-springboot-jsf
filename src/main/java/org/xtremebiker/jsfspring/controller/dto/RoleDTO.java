package org.xtremebiker.jsfspring.controller.dto;

/**
 * Data Transfer Object for Role entity.
 * Maps to Role entity with fields: id (Integer), roleName
 */
public class RoleDTO {

    private Integer id;
    private String roleName;

    // Constructors
    public RoleDTO() {
    }

    public RoleDTO(Integer id, String roleName) {
        this.id = id;
        this.roleName = roleName;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
}
