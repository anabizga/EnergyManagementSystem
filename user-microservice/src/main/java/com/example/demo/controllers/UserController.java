package com.example.demo.controllers;

import com.example.demo.dtos.UserDTO;
import com.example.demo.dtos.UserInfoDTO;
import com.example.demo.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@Validated
@Tag(name = "User Management", description = "Endpoints for managing user information and operations")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get all users", description = "Retrieve a list of all users. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of users retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can access this endpoint")
    })
    @GetMapping
    public ResponseEntity<List<UserInfoDTO>> getUsersInfo(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.findUsers(role));
    }

    @Operation(summary = "Get user by ID", description = "Retrieve a user's information by their ID. Accessible by ADMIN and CLIENT roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - user role not authorized"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserInfoDTO> getUserInfo(
            @Parameter(description = "User role (ADMIN or CLIENT)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "User ID") @PathVariable UUID id) {
        if (!role.equals("ADMIN") && !role.equals("CLIENT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.findUserById(id, role));
    }

    @Operation(summary = "Get user by credential ID", description = "Retrieve user information using their credential ID. Accessible by ADMIN and CLIENT roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - user role not authorized"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/byCredential/{credentialId}")
    public ResponseEntity<?> getUserByCredentialId(
            @Parameter(description = "User role (ADMIN or CLIENT)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Credential ID") @PathVariable UUID credentialId) {
        if (!role.equals("ADMIN") && !role.equals("CLIENT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.findUserByCredentialId(credentialId));
    }

    @Operation(summary = "Update a user", description = "Update the information of an existing user. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can update users"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "User role (must be ADMIN)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "User ID") @PathVariable UUID id,
            @Parameter(description = "Updated user data") @Valid @RequestBody UserDTO user) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        UserInfoDTO updatedUser = userService.update(id, user);
        return ResponseEntity.ok(updatedUser);
    }
}
