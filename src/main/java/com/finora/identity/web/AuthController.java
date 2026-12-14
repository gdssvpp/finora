package com.finora.identity.web;

import com.finora.identity.RegistrationService;
import com.finora.identity.session.InvalidRefreshTokenException;
import com.finora.identity.session.LoginService;
import com.finora.identity.session.RefreshService;
import com.finora.identity.session.SessionManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final RefreshService refreshService;
    private final SessionManagementService sessionManagementService;
    private final RefreshTokenTransport refreshTokenTransport;
    private final AuthCookies authCookies;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService,
            RefreshService refreshService,
            SessionManagementService sessionManagementService,
            RefreshTokenTransport refreshTokenTransport,
            AuthCookies authCookies) {
        this.registrationService = registrationService;
        this.loginService = loginService;
        this.refreshService = refreshService;
        this.sessionManagementService = sessionManagementService;
        this.refreshTokenTransport = refreshTokenTransport;
        this.authCookies = authCookies;
    }

    @PostMapping(path = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register account", description = "Creates an email/password account. Does not open a session.")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return registrationService.register(request);
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Start session", description = "Returns a 15-minute access token. Web clients receive refresh via HttpOnly cookie.")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        LoginService.LoginResult result = loginService.login(request.email(), request.password());
        boolean mobileClient = refreshTokenTransport.isMobileClient(httpRequest);
        if (!mobileClient) {
            authCookies.attachWebSessionCookies(result.refreshToken(), httpResponse);
            return new LoginResponse(result.accessToken(), "Bearer", result.expiresInSeconds(), null);
        }
        return new LoginResponse(
                result.accessToken(), "Bearer", result.expiresInSeconds(), result.refreshToken());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh session", description = "Rotates the refresh token and issues a new access token.")
    public LoginResponse refresh(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String rawRefresh = refreshTokenTransport
                .readRefreshToken(httpRequest)
                .orElseThrow(InvalidRefreshTokenException::new);
        RefreshService.RefreshResult result = refreshService.refresh(rawRefresh);
        if (refreshTokenTransport.isMobileClient(httpRequest)) {
            return new LoginResponse(
                    result.accessToken(), "Bearer", result.expiresInSeconds(), result.refreshToken());
        }
        authCookies.rotateWebRefreshCookie(result.refreshToken(), httpResponse);
        return new LoginResponse(result.accessToken(), "Bearer", result.expiresInSeconds(), null);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Logout current session")
    public void logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        boolean mobileClient = refreshTokenTransport.isMobileClient(httpRequest);
        var refresh = refreshTokenTransport.readRefreshToken(httpRequest);
        if (refresh.isPresent()) {
            sessionManagementService.revokeByRefreshToken(refresh.get());
            if (!mobileClient) {
                authCookies.clearWebSessionCookies(httpResponse);
            }
        }
    }
}