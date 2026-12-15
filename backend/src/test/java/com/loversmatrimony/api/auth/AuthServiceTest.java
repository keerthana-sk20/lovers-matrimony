package com.loversmatrimony.api.auth;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.security.JwtService;
import com.loversmatrimony.api.user.UserRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final VerificationTokenRepository tokens = mock(VerificationTokenRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final EmailDelivery emailDelivery = mock(EmailDelivery.class);
    private final AuthService service = new AuthService(users, tokens, passwordEncoder, jwtService, emailDelivery);

    @Test
    void registrationRejectsAnyoneUnderEighteenBeforePersistence() {
        var request = new AuthDtos.RegisterRequest(
                "A User", LocalDate.now().minusYears(18).plusDays(1), "Woman", "user@example.test",
                "long-enough-password", "Chennai", null, "Marriage", true);

        assertThrows(ApiException.class, () -> service.register(request));
        verifyNoInteractions(users, tokens, passwordEncoder, jwtService, emailDelivery);
    }

    @Test
    void registrationRejectsBcryptPasswordsLongerThan72Utf8Bytes() {
        var request = new AuthDtos.RegisterRequest(
                "A User", LocalDate.now().minusYears(25), "Woman", "user@example.test",
                "é".repeat(37), "Chennai", null, "Marriage", true);

        assertThrows(ApiException.class, () -> service.register(request));
        verifyNoInteractions(users, tokens, passwordEncoder, jwtService, emailDelivery);
    }
}
