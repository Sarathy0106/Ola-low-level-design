package com.ola.controller;

import com.ola.domain.entity.VehicleType;
import com.ola.domain.valueobject.Location;
import com.ola.usecase.driver.RegisterDriverUseCase;
import com.ola.usecase.driver.UpdateDriverLocationUseCase;
import com.ola.usecase.driver.UpdateDriverStatusUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final RegisterDriverUseCase registerDriverUseCase;
    private final UpdateDriverLocationUseCase updateDriverLocationUseCase;
    private final UpdateDriverStatusUseCase updateDriverStatusUseCase;

    public DriverController(RegisterDriverUseCase registerDriverUseCase,
                            UpdateDriverLocationUseCase updateDriverLocationUseCase,
                            UpdateDriverStatusUseCase updateDriverStatusUseCase) {
        this.registerDriverUseCase = registerDriverUseCase;
        this.updateDriverLocationUseCase = updateDriverLocationUseCase;
        this.updateDriverStatusUseCase = updateDriverStatusUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Map<String, String> request) {
        String driverId = registerDriverUseCase.execute(
                request.get("name"),
                request.get("phone"),
                request.get("email"),
                request.get("vehicleNumber"),
                request.get("vehicleModel"),
                VehicleType.valueOf(request.get("vehicleType"))
        );
        return ResponseEntity.ok(Map.of("driverId", driverId, "message", "Driver registered successfully"));
    }

    @PostMapping("/{driverId}/go-online")
    public ResponseEntity<Map<String, String>> goOnline(@PathVariable String driverId,
                                                        @RequestBody Map<String, Object> request) {
        Location location = new Location(
                ((Number) request.get("latitude")).doubleValue(),
                ((Number) request.get("longitude")).doubleValue(),
                (String) request.get("address")
        );
        updateDriverStatusUseCase.goOnline(driverId, location);
        return ResponseEntity.ok(Map.of("message", "Driver is now online", "status", "AVAILABLE"));
    }

    @PostMapping("/{driverId}/go-offline")
    public ResponseEntity<Map<String, String>> goOffline(@PathVariable String driverId) {
        updateDriverStatusUseCase.goOffline(driverId);
        return ResponseEntity.ok(Map.of("message", "Driver is now offline", "status", "OFFLINE"));
    }

    @PatchMapping("/{driverId}/location")
    public ResponseEntity<Map<String, String>> updateLocation(@PathVariable String driverId,
                                                              @RequestBody Map<String, Object> request) {
        Location location = new Location(
                ((Number) request.get("latitude")).doubleValue(),
                ((Number) request.get("longitude")).doubleValue(),
                (String) request.get("address")
        );
        updateDriverLocationUseCase.execute(driverId, location);
        return ResponseEntity.ok(Map.of("message", "Location updated"));
    }
}
