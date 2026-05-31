package com.ola.controller;

import com.ola.domain.entity.Ride;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.valueobject.Fare;
import com.ola.domain.valueobject.Location;
import com.ola.infrastructure.kafka.event.RideEvent;
import com.ola.infrastructure.kafka.publisher.RideEventPublisher;
import com.ola.infrastructure.redis.NearbyDriversCache;
import com.ola.infrastructure.redis.RideStatusCache;
import com.ola.usecase.ride.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RequestRideUseCase requestRideUseCase;
    private final AssignDriverUseCase assignDriverUseCase;
    private final StartRideUseCase startRideUseCase;
    private final CompleteRideUseCase completeRideUseCase;
    private final CancelRideUseCase cancelRideUseCase;
    private final GetRideStatusUseCase getRideStatusUseCase;
    private final GetNearbyDriversUseCase getNearbyDriversUseCase;
    private final CalculateFareUseCase calculateFareUseCase;
    private final RateDriverUseCase rateDriverUseCase;
    private final RatePassengerUseCase ratePassengerUseCase;
    private final RideEventPublisher rideEventPublisher;
    private final RideStatusCache rideStatusCache;
    private final NearbyDriversCache nearbyDriversCache;

    public RideController(RequestRideUseCase requestRideUseCase,
                          AssignDriverUseCase assignDriverUseCase,
                          StartRideUseCase startRideUseCase,
                          CompleteRideUseCase completeRideUseCase,
                          CancelRideUseCase cancelRideUseCase,
                          GetRideStatusUseCase getRideStatusUseCase,
                          GetNearbyDriversUseCase getNearbyDriversUseCase,
                          CalculateFareUseCase calculateFareUseCase,
                          RateDriverUseCase rateDriverUseCase,
                          RatePassengerUseCase ratePassengerUseCase,
                          RideEventPublisher rideEventPublisher,
                          RideStatusCache rideStatusCache,
                          NearbyDriversCache nearbyDriversCache) {
        this.requestRideUseCase = requestRideUseCase;
        this.assignDriverUseCase = assignDriverUseCase;
        this.startRideUseCase = startRideUseCase;
        this.completeRideUseCase = completeRideUseCase;
        this.cancelRideUseCase = cancelRideUseCase;
        this.getRideStatusUseCase = getRideStatusUseCase;
        this.getNearbyDriversUseCase = getNearbyDriversUseCase;
        this.calculateFareUseCase = calculateFareUseCase;
        this.rateDriverUseCase = rateDriverUseCase;
        this.ratePassengerUseCase = ratePassengerUseCase;
        this.rideEventPublisher = rideEventPublisher;
        this.rideStatusCache = rideStatusCache;
        this.nearbyDriversCache = nearbyDriversCache;
    }

    @PostMapping("/request")
    public ResponseEntity<Map<String, String>> requestRide(@RequestBody Map<String, Object> request) {
        String passengerId = (String) request.get("passengerId");
        VehicleType vehicleType = VehicleType.valueOf((String) request.get("vehicleType"));

        Map<String, Object> pm = (Map<String, Object>) request.get("pickup");
        Location pickup = new Location(((Number) pm.get("latitude")).doubleValue(),
                ((Number) pm.get("longitude")).doubleValue(), (String) pm.get("address"));

        Map<String, Object> dm = (Map<String, Object>) request.get("dropoff");
        Location dropoff = new Location(((Number) dm.get("latitude")).doubleValue(),
                ((Number) dm.get("longitude")).doubleValue(), (String) dm.get("address"));

        String rideId = requestRideUseCase.execute(passengerId, pickup, dropoff, vehicleType);

        // Cache status + publish Kafka event
        rideStatusCache.put(rideId, "REQUESTED");
        rideEventPublisher.publish(RideEvent.requested(rideId, passengerId,
                vehicleType.name(), pickup.getAddress(), dropoff.getAddress()));

        return ResponseEntity.ok(Map.of("rideId", rideId, "status", "REQUESTED"));
    }

    @PostMapping("/{rideId}/assign")
    public ResponseEntity<Map<String, String>> assignDriver(@PathVariable String rideId,
                                                            @RequestBody Map<String, String> request) {
        String driverId = request.get("driverId");
        AssignDriverUseCase.AssignResult result = assignDriverUseCase.execute(rideId, driverId);
        return switch (result) {
            case SUCCESS -> {
                rideStatusCache.put(rideId, "ACCEPTED");
                // fetch passengerId for event
                Ride ride = getRideStatusUseCase.execute(rideId);
                rideEventPublisher.publish(RideEvent.assigned(rideId, ride.getPassengerId(), driverId));
                yield ResponseEntity.ok(Map.of("message", "Driver assigned successfully", "status", "ACCEPTED"));
            }
            case DRIVER_TAKEN -> ResponseEntity.badRequest()
                    .body(Map.of("message", "Driver already taken — please pick another driver"));
            case DRIVER_NOT_AVAILABLE -> ResponseEntity.badRequest()
                    .body(Map.of("message", "Driver is not available"));
            case VEHICLE_TYPE_MISMATCH -> ResponseEntity.badRequest()
                    .body(Map.of("message", "Vehicle type mismatch"));
        };
    }

    @PostMapping("/{rideId}/start")
    public ResponseEntity<Map<String, String>> startRide(@PathVariable String rideId,
                                                         @RequestBody Map<String, String> request) {
        String driverId = request.get("driverId");
        startRideUseCase.execute(rideId, driverId);
        rideStatusCache.put(rideId, "IN_PROGRESS");
        rideEventPublisher.publish(RideEvent.started(rideId, driverId));
        return ResponseEntity.ok(Map.of("message", "Ride started", "status", "IN_PROGRESS"));
    }

    @PostMapping("/{rideId}/complete")
    public ResponseEntity<Map<String, Object>> completeRide(@PathVariable String rideId,
                                                            @RequestBody Map<String, String> request) {
        String driverId = request.get("driverId");
        Fare fare = completeRideUseCase.execute(rideId, driverId);
        rideStatusCache.put(rideId, "COMPLETED");
        Ride ride = getRideStatusUseCase.execute(rideId);
        rideEventPublisher.publish(RideEvent.completed(rideId, ride.getPassengerId(),
                driverId, fare.getTotalFare(), fare.getCurrency()));
        return ResponseEntity.ok(Map.of(
                "message", "Ride completed", "status", "COMPLETED",
                "fare", Map.of("baseFare", fare.getBaseFare(), "distanceFare", fare.getDistanceFare(),
                               "surgeFare", fare.getSurgeFare(), "totalFare", fare.getTotalFare(),
                               "currency", fare.getCurrency())
        ));
    }

    @PostMapping("/{rideId}/cancel")
    public ResponseEntity<Map<String, String>> cancelRide(@PathVariable String rideId,
                                                          @RequestBody Map<String, String> request) {
        String requesterId = request.get("requesterId");
        String reason = request.get("reason");
        // get passengerId and driverId before cancelling for event
        Ride ride = getRideStatusUseCase.execute(rideId);
        cancelRideUseCase.execute(rideId, requesterId, reason);
        rideStatusCache.put(rideId, "CANCELLED");
        rideEventPublisher.publish(RideEvent.cancelled(rideId, ride.getPassengerId(),
                ride.getDriverId(), reason));
        return ResponseEntity.ok(Map.of("message", "Ride cancelled", "status", "CANCELLED"));
    }

    @GetMapping("/{rideId}/status")
    public ResponseEntity<Map<String, Object>> getRideStatus(@PathVariable String rideId) {
        // Redis cache hit: return cached status without hitting MySQL
        String cachedStatus = rideStatusCache.get(rideId).orElse(null);
        if (cachedStatus != null && List.of("COMPLETED", "CANCELLED").contains(cachedStatus)) {
            // Terminal states — safe to return from cache
            return ResponseEntity.ok(Map.of("rideId", rideId, "status", cachedStatus, "source", "cache"));
        }
        Ride ride = getRideStatusUseCase.execute(rideId);
        rideStatusCache.put(rideId, ride.getStatus().name()); // refresh cache
        return ResponseEntity.ok(Map.of(
                "rideId", ride.getRideId(),
                "status", ride.getStatus().name(),
                "passengerId", ride.getPassengerId(),
                "driverId", ride.getDriverId() != null ? ride.getDriverId() : "",
                "pickup", ride.getPickupLocation().getAddress(),
                "dropoff", ride.getDropoffLocation().getAddress(),
                "vehicleType", ride.getVehicleType().name(),
                "source", "db"
        ));
    }

    @GetMapping("/nearby-drivers")
    public ResponseEntity<List<Map<String, Object>>> getNearbyDrivers(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam String address,
            @RequestParam(required = false) String vehicleType) {

        // Redis cache hit
        List<Map<String, Object>> cached = nearbyDriversCache.get(latitude, longitude).orElse(null);
        if (cached != null) {
            return ResponseEntity.ok(cached);
        }

        Location location = new Location(latitude, longitude, address);
        VehicleType type = vehicleType != null ? VehicleType.valueOf(vehicleType) : null;
        List<Map<String, Object>> result = getNearbyDriversUseCase.execute(location, type).stream()
                .map(nd -> Map.<String, Object>of(
                        "driverId",    nd.driver().getDriverId(),
                        "name",        nd.driver().getName(),
                        "vehicleType", nd.driver().getVehicleType().name(),
                        "vehicleNumber", nd.driver().getVehicleNumber(),
                        "rating",      nd.driver().getRating(),
                        "distanceKm",  Math.round(nd.distanceKm() * 100.0) / 100.0,
                        "etaMinutes",  (int) Math.ceil(nd.etaMinutes())
                ))
                .toList();

        nearbyDriversCache.put(latitude, longitude, result); // cache for 30s
        return ResponseEntity.ok(result);
    }

    @GetMapping("/estimate-fare")
    public ResponseEntity<Map<String, Object>> estimateFare(
            @RequestParam double pickupLat, @RequestParam double pickupLon,
            @RequestParam double dropoffLat, @RequestParam double dropoffLon,
            @RequestParam String vehicleType) {
        Location pickup = new Location(pickupLat, pickupLon, "");
        Location dropoff = new Location(dropoffLat, dropoffLon, "");
        double distanceKm = pickup.distanceTo(dropoff);
        Fare fare = calculateFareUseCase.execute(distanceKm, VehicleType.valueOf(vehicleType));
        return ResponseEntity.ok(Map.of("distanceKm", distanceKm,
                "estimatedFare", fare.getTotalFare(), "currency", fare.getCurrency()));
    }

    @PostMapping("/{rideId}/rate-driver")
    public ResponseEntity<Map<String, String>> rateDriver(@PathVariable String rideId,
                                                          @RequestBody Map<String, Object> request) {
        rateDriverUseCase.execute(rideId, (String) request.get("passengerId"),
                ((Number) request.get("rating")).doubleValue());
        return ResponseEntity.ok(Map.of("message", "Driver rated successfully"));
    }

    @PostMapping("/{rideId}/rate-passenger")
    public ResponseEntity<Map<String, String>> ratePassenger(@PathVariable String rideId,
                                                             @RequestBody Map<String, Object> request) {
        ratePassengerUseCase.execute(rideId, (String) request.get("driverId"),
                ((Number) request.get("rating")).doubleValue());
        return ResponseEntity.ok(Map.of("message", "Passenger rated successfully"));
    }
}
