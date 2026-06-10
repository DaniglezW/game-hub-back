package com.game.core.auth.service.interfaces;

import com.game.core.auth.dto.LoginRequest;
import com.game.core.auth.dto.RegisterRequest;

public interface IAuthService {

    void register(RegisterRequest request);

    String login(LoginRequest request);

    String refreshToken(String refreshToken);

    Boolean validateToken(String token);

}
