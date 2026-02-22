package com.example.demo.controllers;

import com.example.demo.dtos.HourlyConsumptionDTO;
import com.example.demo.services.HourlyConsumptionService;
import io.swagger.v3.oas.annotations.Parameter;
import org.apache.coyote.Response;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/consumption")
public class HourlyConsumptionController {
    private final HourlyConsumptionService service;

    public HourlyConsumptionController(HourlyConsumptionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<?> getAll(@Parameter(description = "User role (must be ADMIN)")
                                    @RequestHeader("X-User-Role") String role) {
        if (!role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<?> getByDeviceAndDate(@Parameter(description = "User role (ADMIN or CLIENT)")
                                                @RequestHeader("X-User-Role") String role, @PathVariable UUID deviceId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (!role.equals("ADMIN") && !role.equals("CLIENT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.getByDeviceIdAndDate(deviceId, date));
    }
}
