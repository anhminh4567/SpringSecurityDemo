package demo.security.stateless.controllers;

import demo.security.stateless.dtos.AuthResponse;
import demo.security.stateless.models.User;
import demo.security.stateless.models.UserRolesEnum;
import demo.security.stateless.repositories.UserRepository;
import demo.security.stateless.services.JwtService;
import demo.security.stateless.services.RefreshTokenService;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

record RegisterRequest(@NotEmpty String email,@NotEmpty String password) {}
record LoginRequest(String username, String password) {}
record RefreshRequest(String refreshToken) {}
record LogoutRequest(String refreshToken) {}

@RestController("Authentication Controller")
@RequestMapping()
public class AuthenticationController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthenticationController(AuthenticationManager authenticationManager,
                                    JwtService jwtService,
                                    RefreshTokenService refreshTokenService,
                                    UserRepository userRepository,
                                    PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        var encryptedPass = passwordEncoder.encode(request.password());
        var user = new User();
        user.setEmail(request.email());
        user.setPassword(encryptedPass);
        user.setRole(UserRolesEnum.USER);// Hash password in production
        var savedUser = userRepository.save(user);
        return login(new LoginRequest(savedUser.getEmail(), request.password()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );
        // Extract roles
        Collection<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        // Generate tokens
        String accessToken = jwtService.generateAccessToken(request.username(), roles);
        String refreshToken = jwtService.generateRefreshToken(request.username());
        // Store refresh token
        refreshTokenService.storeRefreshToken(request.username(), refreshToken);

        return ResponseEntity.ok(new AuthResponse(accessToken, refreshToken));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        String refreshToken = request.refreshToken();
        // Validate refresh token
        if (!jwtService.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String username = jwtService.getUsernameFromToken(refreshToken);
        // Check if refresh token exists in store
        if (!refreshTokenService.validateRefreshToken(username, refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // Get user roles (from database or UserDetailsService)
        Collection<String> roles = getUserRoles(username);
        // Generate new access token
        String newAccessToken = jwtService.generateAccessToken(username, roles);
        // Optionally rotate refresh token
        String newRefreshToken = jwtService.generateRefreshToken(username);
        refreshTokenService.storeRefreshToken(username, newRefreshToken);

        return ResponseEntity.ok(new AuthResponse(newAccessToken,refreshToken));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody LogoutRequest request) {
        String username = jwtService.getUsernameFromToken(request.refreshToken());
        refreshTokenService.deleteRefreshToken(username);
        return ResponseEntity.ok().build();
    }

    // Helper method - implement based on your UserDetailsService
    private Collection<String> getUserRoles(String username) {
        return new ArrayList<>(); // Replace with actual role retrieval logic
    }
}
