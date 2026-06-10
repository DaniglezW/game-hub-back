package com.game.core.auth.controller.api;

import com.game.core.auth.dto.LoginRequest;
import com.game.core.auth.dto.RegisterRequest;
import com.game.core.common.dto.ApiGameResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import static com.game.core.common.util.Constants.AUTH;

@RequestMapping(AUTH)
public interface IAuthControllerAPI {

    @PostMapping("/register")
    ApiGameResponse<Void> register(@RequestBody RegisterRequest request);

    @PostMapping("/login")
    ApiGameResponse<Void> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response
    );

    @PostMapping("/refresh")
    ApiGameResponse<Void> refresh(
            String token,
            HttpServletResponse response
    );

    @PostMapping("/verify")
    ApiGameResponse<Boolean> verify(String token);
}
