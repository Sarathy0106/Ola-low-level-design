package com.ola.controller;

import com.ola.domain.entity.Passenger;
import com.ola.usecase.passenger.GetPassengerProfileUseCase;
import com.ola.usecase.passenger.RegisterPassengerUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController {

    private final RegisterPassengerUseCase registerPassengerUseCase;
    private final GetPassengerProfileUseCase getPassengerProfileUseCase;

    public PassengerController(RegisterPassengerUseCase registerPassengerUseCase,
                               GetPassengerProfileUseCase getPassengerProfileUseCase) {
        this.registerPassengerUseCase = registerPassengerUseCase;
        this.getPassengerProfileUseCase = getPassengerProfileUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Map<String, String> request) {
        String passengerId = registerPassengerUseCase.execute(
                request.get("name"),
                request.get("phone"),
                request.get("email")
        );
        return ResponseEntity.ok(Map.of("passengerId", passengerId, "message", "Passenger registered successfully"));
    }

    @GetMapping("/{passengerId}")
    public ResponseEntity<Map<String, Object>> getProfile(@PathVariable String passengerId) {
        Passenger passenger = getPassengerProfileUseCase.execute(passengerId);
        return ResponseEntity.ok(Map.of(
                "passengerId", passenger.getPassengerId(),
                "name", passenger.getName(),
                "phone", passenger.getPhone(),
                "email", passenger.getEmail(),
                "rating", passenger.getRating(),
                "totalTrips", passenger.getTotalTrips()
        ));
    }
}
