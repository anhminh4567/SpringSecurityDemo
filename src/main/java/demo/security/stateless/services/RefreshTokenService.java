package demo.security.stateless.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class RefreshTokenService {
    // In production, use Redis or Database
    private final Map<String, String> refreshTokenStore = new ConcurrentHashMap<>();
    private final JwtService jwtService;

    public RefreshTokenService(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public void storeRefreshToken(String username, String refreshToken) {
        refreshTokenStore.put(username, refreshToken);
    }

    public boolean validateRefreshToken(String username, String refreshToken) {
        String storedToken = refreshTokenStore.get(username);
        return storedToken != null
                && storedToken.equals(refreshToken)
                && jwtService.validateToken(refreshToken)
                && "refresh".equals(jwtService.getTokenType(refreshToken));
    }

    public void deleteRefreshToken(String username) {
        refreshTokenStore.remove(username);
    }
}
