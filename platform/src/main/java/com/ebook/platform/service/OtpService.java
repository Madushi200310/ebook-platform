package com.ebook.platform.service;

import com.ebook.platform.model.OtpCode;
import com.ebook.platform.repository.OtpRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpRepository otpRepository;
    private final JavaMailSender mailSender;

    @Value("${otp.expiry-minutes:5}")
    private int otpExpiryMinutes;

    @Transactional
    public void generateAndSendOtp(String email) {
        String code = generateCode();

        OtpCode otpCode = OtpCode.builder()
                .email(email)
                .code(code)
                .used(false)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .build();

        otpRepository.save(otpCode);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("E-Book Platform - Your OTP Code");
            message.setText(
                    "Hello!\n\n" +
                            "Your OTP code is: " + code + "\n\n" +
                            "This code is valid for " + otpExpiryMinutes + " minutes.\n\n" +
                            "If you did not request this, please ignore this email.\n\n" +
                            "E-Book Platform"
            );
            mailSender.send(message);
            log.info("OTP sent to email: {}", email);
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", email, e.getMessage());
        }
    }

    @Transactional
    public boolean verifyOtp(String email, String code) {
        OtpCode otpCode = otpRepository
                .findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email)
                .orElse(null);

        if (otpCode == null) return false;
        if (otpCode.getExpiresAt().isBefore(LocalDateTime.now())) return false;
        if (!otpCode.getCode().equals(code)) return false;

        otpCode.setUsed(true);
        otpRepository.save(otpCode);
        return true;
    }

    private String generateCode() {
        int code = 100000 + new SecureRandom().nextInt(900000);
        return String.valueOf(code);
    }
}