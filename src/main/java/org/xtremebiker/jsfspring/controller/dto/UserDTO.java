package org.xtremebiker.jsfspring.controller.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Data Transfer Object for User entity.
 * Maps to User entity with fields: id (Integer), username, password, role
 */
public class UserDTO {

    private Integer id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    private String roleName;

    private Integer roleId;

    // Constructors
    public UserDTO() {
    }

    public UserDTO(Integer id, String username, String roleName, Integer roleId) {
        this.id = id;
        this.username = username;
        this.roleName = roleName;
        this.roleId = roleId;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }
}
