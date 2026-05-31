package com.ola.config;

import com.ola.domain.repository.*;
import com.ola.infrastructure.jpa.repository.*;
import com.ola.infrastructure.mysql.*;
import com.ola.infrastructure.persistence.MockPaymentGateway;
import com.ola.usecase.driver.*;
import com.ola.usecase.passenger.*;
import com.ola.usecase.payment.*;
import com.ola.usecase.ride.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    // ── Repositories — backed by MySQL via JPA ────────────────────────────────
    // To swap to a different DB, replace the implementation here only.

    @Bean
    public RideRepository rideRepository(RideJpaRepository jpa) {
        return new MySqlRideRepository(jpa);
    }

    @Bean
    public DriverRepository driverRepository(DriverJpaRepository jpa) {
        return new MySqlDriverRepository(jpa);
    }

    @Bean
    public PassengerRepository passengerRepository(PassengerJpaRepository jpa) {
        return new MySqlPassengerRepository(jpa);
    }

    @Bean
    public PaymentRepository paymentRepository(PaymentJpaRepository jpa) {
        return new MySqlPaymentRepository(jpa);
    }

    @Bean
    public PaymentGateway paymentGateway() {
        return new MockPaymentGateway(); // swap with RazorpayGateway / StripeGateway
    }

    // DriverLockRepository is wired in RedisConfig (needs StringRedisTemplate)

    // ── Ride use cases ─────────────────────────────────────────────────────────

    @Bean
    public CalculateFareUseCase calculateFareUseCase() {
        return new CalculateFareUseCase();
    }

    @Bean
    public RequestRideUseCase requestRideUseCase(RideRepository r, PassengerRepository p) {
        return new RequestRideUseCase(r, p);
    }

    @Bean
    public AssignDriverUseCase assignDriverUseCase(RideRepository r, DriverRepository d,
                                                    DriverLockRepository lock) {
        return new AssignDriverUseCase(r, d, lock);
    }

    @Bean
    public StartRideUseCase startRideUseCase(RideRepository r) {
        return new StartRideUseCase(r);
    }

    @Bean
    public CompleteRideUseCase completeRideUseCase(RideRepository r, DriverRepository d,
                                                    DriverLockRepository lock,
                                                    CalculateFareUseCase fare) {
        return new CompleteRideUseCase(r, d, lock, fare);
    }

    @Bean
    public CancelRideUseCase cancelRideUseCase(RideRepository r, DriverRepository d,
                                                DriverLockRepository lock) {
        return new CancelRideUseCase(r, d, lock);
    }

    @Bean
    public GetRideStatusUseCase getRideStatusUseCase(RideRepository r) {
        return new GetRideStatusUseCase(r);
    }

    @Bean
    public GetNearbyDriversUseCase getNearbyDriversUseCase(DriverRepository d) {
        return new GetNearbyDriversUseCase(d);
    }

    @Bean
    public RateDriverUseCase rateDriverUseCase(RideRepository r, DriverRepository d) {
        return new RateDriverUseCase(r, d);
    }

    @Bean
    public RatePassengerUseCase ratePassengerUseCase(RideRepository r, PassengerRepository p) {
        return new RatePassengerUseCase(r, p);
    }

    // ── Driver use cases ───────────────────────────────────────────────────────

    @Bean
    public RegisterDriverUseCase registerDriverUseCase(DriverRepository d) {
        return new RegisterDriverUseCase(d);
    }

    @Bean
    public UpdateDriverLocationUseCase updateDriverLocationUseCase(DriverRepository d) {
        return new UpdateDriverLocationUseCase(d);
    }

    @Bean
    public UpdateDriverStatusUseCase updateDriverStatusUseCase(DriverRepository d) {
        return new UpdateDriverStatusUseCase(d);
    }

    // ── Passenger use cases ────────────────────────────────────────────────────

    @Bean
    public RegisterPassengerUseCase registerPassengerUseCase(PassengerRepository p) {
        return new RegisterPassengerUseCase(p);
    }

    @Bean
    public GetPassengerProfileUseCase getPassengerProfileUseCase(PassengerRepository p) {
        return new GetPassengerProfileUseCase(p);
    }

    // ── Payment use cases ──────────────────────────────────────────────────────

    @Bean
    public InitiatePaymentUseCase initiatePaymentUseCase(RideRepository r, PaymentRepository p) {
        return new InitiatePaymentUseCase(r, p);
    }

    @Bean
    public ProcessPaymentUseCase processPaymentUseCase(PaymentRepository p, PaymentGateway gw) {
        return new ProcessPaymentUseCase(p, gw);
    }

    @Bean
    public RefundPaymentUseCase refundPaymentUseCase(PaymentRepository p, PaymentGateway gw) {
        return new RefundPaymentUseCase(p, gw);
    }

    @Bean
    public GetPaymentUseCase getPaymentUseCase(PaymentRepository p) {
        return new GetPaymentUseCase(p);
    }
}
