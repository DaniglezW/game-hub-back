package com.game.core.auth.controller;

import com.game.core.auth.controller.api.IAuthControllerAPI;
import com.game.core.auth.dto.LoginRequest;
import com.game.core.auth.dto.RegisterRequest;
import com.game.core.auth.service.interfaces.IAuthService;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.common.exception.PracticeException;
import com.game.core.common.util.Constants;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@ConditionalOnProperty(name = "jwt.enabled", havingValue = "true")
public class AuthController implements IAuthControllerAPI {

    private final IAuthService authService;

    public AuthController(IAuthService authService) {
        this.authService = authService;
    }

    @Override
    public ApiGameResponse<Void> register(@RequestBody RegisterRequest request) {
        log.info("Entering register controller");
        try {
            authService.register(request);
            return ApiGameResponse.<Void>builder()
                    .success(true)
                    .message("User registered successfully")
                    .build();
        } catch (Exception e) {
            throw new PracticeException(Constants.ERROR_CODE, "Error during registration: " + e.getMessage());
        }
    }

    @Override
    public ApiGameResponse<Void> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        log.info("Entering login controller");
        try {
            String token = authService.login(request);
            response.setHeader("Set-Cookie", "token=" + token + "; Secure; SameSite=Strict; Path=/; Max-Age=3600");

            return ApiGameResponse.<Void>builder()
                    .success(true)
                    .message("Successful login")
                    .build();
        } catch (Exception e) {
            throw new PracticeException(Constants.ERROR_CODE, "Error during login: " + e.getMessage());
        }
    }

    @Override
    public ApiGameResponse<Void> refresh(@CookieValue(value = "token", required = false) String token,
                                         HttpServletResponse response) {
        log.info("Entering refresh controller");
        try {
            if (token == null) {
                throw new PracticeException(Constants.ERROR_CODE, "No token provided");
            }
            String newToken = authService.refreshToken(token);
            response.setHeader("Set-Cookie", "token=" + newToken + "; Secure; SameSite=Strict; Path=/; Max-Age=3600");

            return ApiGameResponse.<Void>builder()
                    .success(true)
                    .message("Refresh token successful")
                    .build();
        } catch (Exception e) {
            throw new PracticeException(Constants.ERROR_CODE, "Error during token refresh: " + e.getMessage());
        }
    }

    @Override
    public ApiGameResponse<Boolean> verify(@CookieValue(value = "token", required = false) String token) {
        log.info("Entering verify controller");
        try {
            boolean valid = token != null && authService.validateToken(token);
            return ApiGameResponse.<Boolean>builder()
                    .success(true)
                    .message(valid ? "Token valid" : "Token invalid")
                    .data(valid)
                    .build();
        } catch (Exception e) {
            throw new PracticeException(Constants.ERROR_CODE, "Error during token verification: " + e.getMessage());
        }
    }
}
