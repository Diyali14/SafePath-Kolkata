package com.safepath.kolkata.auth.service;

import com.safepath.kolkata.auth.dto.PinRecoveryInitiateRequest;
import com.safepath.kolkata.auth.dto.PinRecoveryResponse;
import com.safepath.kolkata.auth.dto.PinRecoveryVerifyRequest;
import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.common.exception.UnauthorizedException;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PinRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(PinRecoveryService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;

    // Cache of active recovery OTPs: email -> OtpRecord
    private final Map<String, OtpRecord> activeOtps = new ConcurrentHashMap<>();

    public void initiatePinRecovery(PinRecoveryInitiateRequest request) {
        String cleanEmail = request.getEmail().toLowerCase().trim();

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", cleanEmail));

        if (!user.isEnabled()) {
            throw new UnauthorizedException("User account is disabled");
        }

        // Generate 6-digit random code
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plusSeconds(600); // 10 minutes

        activeOtps.put(cleanEmail, new OtpRecord(otp, expiresAt));
        log.info("Generated PIN recovery code for user {}: [ACTIVE FOR 10 MINS]", user.getId());
    }

    public PinRecoveryResponse verifyPinRecovery(PinRecoveryVerifyRequest request) {
        String cleanEmail = request.getEmail().toLowerCase().trim();
        String code = request.getRecoveryCode().trim();

        OtpRecord record = activeOtps.get(cleanEmail);
        if (record == null || record.isExpired() || !record.code.equals(code)) {
            throw new UnauthorizedException("Invalid or expired PIN recovery code");
        }

        // Remove OTP once used
        activeOtps.remove(cleanEmail);

        // Generate single-use reset authorization token valid for 5 minutes
        String resetToken = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusSeconds(300);

        return PinRecoveryResponse.builder()
                .message("Verification successful. Device PIN may now be safely updated in local keystore.")
                .resetAuthorizationToken(resetToken)
                .expiresAt(expiresAt)
                .build();
    }

    private record OtpRecord(String code, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
