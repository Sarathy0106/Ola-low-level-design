package com.ola.usecase.payment;

import com.ola.domain.entity.Payment;
import com.ola.domain.entity.PaymentMethod;
import com.ola.domain.entity.Ride;
import com.ola.domain.entity.RideStatus;
import com.ola.domain.repository.PaymentRepository;
import com.ola.domain.repository.RideRepository;

import java.util.UUID;

/**
 * Creates a PENDING payment record after a ride completes.
 * The actual charge happens in ProcessPaymentUseCase so the two
 * steps can be retried independently (network failures, timeouts).
 */
public class InitiatePaymentUseCase {
    private final RideRepository rideRepository;
    private final PaymentRepository paymentRepository;

    public InitiatePaymentUseCase(RideRepository rideRepository, PaymentRepository paymentRepository) {
        this.rideRepository = rideRepository;
        this.paymentRepository = paymentRepository;
    }

    public String execute(String rideId, PaymentMethod paymentMethod) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new IllegalStateException("Payment can only be initiated for a COMPLETED ride");
        }

        if (ride.getFare() == null) {
            throw new IllegalStateException("Ride has no fare calculated");
        }

        // prevent duplicate payment for same ride
        paymentRepository.findByRideId(rideId).ifPresent(existing -> {
            throw new IllegalStateException("Payment already initiated for this ride: " + existing.getPaymentId());
        });

        String paymentId = UUID.randomUUID().toString();
        Payment payment = new Payment(
                paymentId,
                rideId,
                ride.getPassengerId(),
                ride.getFare().getTotalFare(),
                ride.getFare().getCurrency(),
                paymentMethod
        );
        paymentRepository.save(payment);
        return paymentId;
    }
}
