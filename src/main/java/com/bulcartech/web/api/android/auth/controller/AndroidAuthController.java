package com.bulcartech.web.api.android.auth.controller;

import com.bulcartech.web.api.android.auth.dto.LoginRequest;
import com.bulcartech.web.api.android.auth.dto.LoginResponse;
import com.bulcartech.web.api.android.auth.service.AndroidAuthService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/android/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AndroidAuthController {

    private final AndroidAuthService authService;

    public AndroidAuthController(AndroidAuthService authService) {
        this.authService = authService;
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
