package com.example.demo.controllers;

import com.example.demo.config.JwtUtil;
import com.example.demo.dtos.*;
import com.example.demo.services.CredentialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@Validated
@Tag(name = "Authentication & Credential Management", description = "Endpoints for authentication, registration, token validation, and credential management")
public class CredentialController {

    private final CredentialService credentialService;
    private final JwtUtil jwtUtil;

    public CredentialController(CredentialService credentialService, JwtUtil jwtUtil) {
        this.credentialService = credentialService;
        this.jwtUtil = jwtUtil;
    }

    @Operation(summary = "Get all credentials", description = "Retrieve a list of all credentials. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credentials retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can access this endpoint")
    })
    @GetMapping("/credentials")
    public ResponseEntity<List<CredentialDTO>> getUsers(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(credentialService.findCredentials());
    }

    @Operation(summary = "Get credential by ID", description = "Retrieve a credential by its unique ID. Accessible by ADMIN and CLIENT roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credential found successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - unauthorized role"),
            @ApiResponse(responseCode = "404", description = "Credential not found")
    })
    @GetMapping("/credentials/{id}")
    public ResponseEntity<CredentialDTO> getUser(
            @Parameter(description = "User role (ADMIN or CLIENT)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Credential ID") @PathVariable UUID id) {
        if (!role.equals("ADMIN") && !role.equals("CLIENT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(credentialService.findCredentialsById(id));
    }

    @Operation(summary = "Register a new user", description = "Create a new credential and register a user in both the credential and user services.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration data or username already exists")
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Parameter(description = "Registration data including username, password, and user details")
            @Valid @RequestBody RegisterUserDTO user) {
        return ResponseEntity.ok(credentialService.insert(user));
    }

    @Operation(summary = "User login", description = "Authenticate a user and return a valid JWT token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful - JWT token returned"),
            @ApiResponse(responseCode = "401", description = "Invalid username or password")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Parameter(description = "Login credentials (username and password)")
            @RequestBody LoginRequestDTO loginRequest) {
        String token = jwtUtil.generateToken(credentialService.login(loginRequest));
        return ResponseEntity.ok(new TokenResponse(token));
    }

    @Operation(summary = "Change password", description = "Change password for a specific credential. Accessible only by CLIENT role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only CLIENT can change password"),
            @ApiResponse(responseCode = "400", description = "Old password does not match or invalid input")
    })
    @PatchMapping("/credentials/{id}/password")
    public ResponseEntity<?> changePassword(
            @Parameter(description = "User role (must be CLIENT)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Credential ID") @PathVariable UUID id,
            @Parameter(description = "Password change data (old and new passwords)")
            @Valid @RequestBody ChangePasswordDTO changePasswordDTO) {
        if (!role.equals("CLIENT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        credentialService.changePassword(id, changePasswordDTO);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Update user role", description = "Update a user's role. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User role updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can update roles"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PatchMapping("/credentials/{id}/role")
    public ResponseEntity<CredentialDTO> updateUserRole(
            @Parameter(description = "User role (must be ADMIN)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Credential ID") @PathVariable UUID id,
            @Parameter(description = "Updated role data") @RequestBody UpdateUserRoleDTO updateUserRoleDTO) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(credentialService.updateUserRole(id, updateUserRoleDTO));
    }

    @Operation(summary = "Validate JWT token", description = "Validate a JWT token and extract the user's role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token is valid"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired token"),
            @ApiResponse(responseCode = "500", description = "Server error while validating token")
    })
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(
            @Parameter(description = "Bearer token (Authorization header)")
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring("Bearer ".length());
        try {
            if (!jwtUtil.validateToken(token) || token.isEmpty()) {
                return ResponseEntity.status(401).body("Incorrect token");
            }
            return ResponseEntity.ok()
                    .header("X-User-Role", jwtUtil.extractRole(token))
                    .build();
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(ex.getMessage());
        }
    }

    @Operation(summary = "Delete a credential", description = "Delete a credential by its ID. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credential deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can delete credentials"),
            @ApiResponse(responseCode = "404", description = "Credential not found")
    })
    @DeleteMapping("/credentials/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "User role (must be ADMIN)") @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Credential ID") @PathVariable UUID id) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        credentialService.deleteCredential(id);
        return ResponseEntity.ok().build();
    }
}
