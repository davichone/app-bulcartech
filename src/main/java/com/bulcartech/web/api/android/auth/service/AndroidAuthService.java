package com.bulcartech.web.api.android.auth.service;

import com.bulcartech.web.api.android.auth.dto.LoginRequest;
import com.bulcartech.web.api.android.auth.dto.LoginResponse;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.security.AuthenticatedUser;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AndroidAuthService {

    private final AuthenticationManager authenticationManager;
    private final AndroidTokenService tokenService;
    private final UserRepository userRepository;

    public AndroidAuthService(AuthenticationManager authenticationManager,
                              AndroidTokenService tokenService,
                              UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.username().trim(), request.password()
                    )
            );
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        if (!(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new InvalidCredentialsException();
        }

        userRepository.updateLastAccess(user.getId(), LocalDateTime.now());
        return tokenService.issueToken(user);
    }
}
