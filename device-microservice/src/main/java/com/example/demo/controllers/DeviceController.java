package com.example.demo.controllers;

import com.example.demo.dtos.DeviceDTO;
import com.example.demo.services.DeviceService;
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
@RequestMapping("/devices")
@Validated
@Tag(name = "Device Management", description = "Endpoints for managing devices, assignments, and related operations")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(summary = "Get all devices", description = "Retrieve a list of all devices in the system. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Devices retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can access this endpoint")
    })
    @GetMapping
    public ResponseEntity<List<DeviceDTO>> getDevices(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(deviceService.findDevices());
    }

    @Operation(summary = "Get device by ID", description = "Retrieve detailed information about a specific device by its ID. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can access this endpoint"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DeviceDTO> getDevice(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Device ID")
            @PathVariable UUID id) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(deviceService.findDeviceById(id));
    }

    @Operation(summary = "Get devices by user ID", description = "Retrieve all devices assigned to a specific user. Accessible by ADMIN and CLIENT roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Devices for the given user retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - unauthorized role"),
            @ApiResponse(responseCode = "404", description = "No devices found for the specified user")
    })
    @GetMapping("/byUserId/{userId}")
    public ResponseEntity<?> getDevicesByUserId(
            @Parameter(description = "User role (ADMIN or CLIENT)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "User ID")
            @PathVariable UUID userId) {
        if (!role.equals("ADMIN") && !role.equals("CLIENT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(deviceService.findDeviceByUserId(userId));
    }

    @Operation(summary = "Create a new device", description = "Add a new device to the system. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device created successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can create devices"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<?> create(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Device data")
            @Valid @RequestBody DeviceDTO device) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(deviceService.insert(device));
    }

    @Operation(summary = "Update a device", description = "Update details of an existing device. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can update devices"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DeviceDTO> update(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Device ID")
            @PathVariable UUID id,
            @Parameter(description = "Updated device data")
            @Valid @RequestBody DeviceDTO device) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        DeviceDTO updatedDevice = deviceService.update(id, device);
        return ResponseEntity.ok(updatedDevice);
    }

    @Operation(summary = "Delete a device by ID", description = "Delete a device using its unique ID. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can delete devices"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Device ID")
            @PathVariable UUID id) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        deviceService.deleteDevice(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Unassign all devices from a user", description = "Remove all device-user associations for a specific user. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Devices unassigned successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can perform this operation"),
            @ApiResponse(responseCode = "404", description = "No devices found for the specified user")
    })
    @DeleteMapping("/byUserId/{userId}")
    public ResponseEntity<?> deleteDevicesByUserId(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "User ID")
            @PathVariable UUID userId) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        deviceService.deleteDevicesByUserId(userId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Assign a user to a device", description = "Assign a specific user to a device. Accessible only by ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User assigned to device successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - only ADMIN can assign users"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PatchMapping("/{id}/user")
    public ResponseEntity<?> assignUser(
            @Parameter(description = "User role (must be ADMIN)")
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "Device ID")
            @PathVariable UUID id,
            @Parameter(description = "User ID to assign")
            @RequestBody UUID userId) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(deviceService.assignUser(id, userId));
    }
}
