package com.freebyzone.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.entity.PhoneCode;
import com.freebyzone.auth.exception.AuthException;
import com.freebyzone.auth.repository.PhoneCodeRepository;

@Service
public class PhoneCodeService {

    private static final Duration VALID_FOR = Duration.ofMinutes(5);
    private static final Duration RESEND_AFTER = Duration.ofMinutes(1);
    private static final int MAX_ATTEMPTS = 5;

    private final SecureRandom random = new SecureRandom();
    private final PhoneCodeRepository codes;
    private final PasswordEncoder encoder;

    public PhoneCodeService(PhoneCodeRepository codes, PasswordEncoder encoder) {
        this.codes = codes;
        this.encoder = encoder;
    }

    @Transactional
    public String create(String phone) {
        String code = "%06d".formatted(random.nextInt(1_000_000));
        Instant now = Instant.now();
        int saved = codes.saveNewCode(phone, encoder.encode(code), now, now.plus(VALID_FOR), now.minus(RESEND_AFTER));
        if (saved == 0) {
            throw new AuthException(HttpStatus.TOO_MANY_REQUESTS, "Please wait one minute before asking for a new code.");
        }
        return code;
    }

    @Transactional(noRollbackFor = AuthException.class)
    public void check(String phone, String code) {
        boolean correct = codes.useAttempt(phone, MAX_ATTEMPTS, Instant.now()) == 1
                && codes.findById(phone).map(PhoneCode::getCodeHash)
                        .filter(hash -> encoder.matches(code, hash)).isPresent();
        if (!correct) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "The code is wrong or has expired.");
        }
        codes.deleteById(phone);
    }
}
