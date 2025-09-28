package com.nc.spbms.service;

import com.nc.spbms.dto.AuthRequestDto;
import com.nc.spbms.dto.AuthResponseDto;
import com.nc.spbms.dto.RegisterRequestDto;
import com.nc.spbms.exception.BadRequestException;
import com.nc.spbms.exception.TokenNotFoundException;
import com.nc.spbms.model.RefreshToken;
import com.nc.spbms.model.Role;
import com.nc.spbms.model.User;
import com.nc.spbms.repository.RoleRepository;
import com.nc.spbms.repository.UserRepository;
import com.nc.spbms.security.jwt.JwtProvider;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, JwtProvider jwtProvider, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResponseDto register(RegisterRequestDto req) {
        if (userRepository.existsByEmail(req.getEmail())){
            throw new BadRequestException("Email Already in use");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setPhoneNumber(req.getPhoneNumber());

        Role userRole = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER is not found"));
        user.getRoles().add(userRole);
        userRepository.save(user);


        String accessToken = jwtProvider.createAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponseDto(accessToken, refreshToken.getToken(), jwtProvider.getAccessTokenMs());

    }

    public AuthResponseDto login(AuthRequestDto req){
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())){
            throw new BadCredentialsException("Invalid email or password");
        }

        String accessToken = jwtProvider.createAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponseDto(accessToken, refreshToken.getToken(), jwtProvider.getAccessTokenMs());
    }

    @Transactional
    public AuthResponseDto refreshToken(String refreshTokenString) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenString)
                .orElseThrow(()-> new TokenNotFoundException("Refresh token not found"));

        refreshTokenService.revoke(refreshToken);

        User user = refreshToken.getUser();
        RefreshToken newRefresh = refreshTokenService.createRefreshToken(user);
        String accessToken = jwtProvider.createAccessToken(user);
        return new AuthResponseDto(accessToken, newRefresh.getToken(), jwtProvider.getAccessTokenMs());
    }

    public void logout(String refreshTokenString){
        refreshTokenService.findByToken(refreshTokenString)
                .ifPresent(refreshTokenService::revoke);
    }

}
