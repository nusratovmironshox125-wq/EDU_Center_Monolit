package uz.educenter.auth.auth.service;

import uz.educenter.auth.auth.dto.LoginRequest;
import uz.educenter.auth.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse login(LoginRequest request);

    TokenResponse refresh(String refreshToken);

    void logout(String refreshToken);
}
