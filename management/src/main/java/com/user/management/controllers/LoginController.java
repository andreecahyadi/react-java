package com.user.management.controllers;

import com.user.management.models.LoginRequest;
import com.user.management.models.LoginResponse;
import com.user.management.utils.security.CookieUtil;
import com.user.management.utils.security.JwtUtil;
import com.user.management.utils.security.TokenBlacklist;
import com.user.management.utils.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class LoginController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final TokenBlacklist tokenBlacklist;
    private final CookieUtil cookieUtil;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userPrincipal);

        response.addCookie(cookieUtil.createTokenCookie(token));

        return LoginResponse.builder()
                .username(userPrincipal.getUsername())
                .role(userPrincipal.getRole())
                .build();
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        String token = cookieUtil.extractTokenFromCookies(request);

        if (token != null) {
            long expiration = jwtUtil.extractExpiration(token).getTime();
            tokenBlacklist.blacklist(token, expiration);
        }

        response.addCookie(cookieUtil.clearTokenCookie());
        return "Logged out successfully";
    }
}
