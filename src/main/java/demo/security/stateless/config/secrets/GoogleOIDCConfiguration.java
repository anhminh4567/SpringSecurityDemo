package demo.security.stateless.config.secrets;

import org.springframework.beans.factory.annotation.Value;

public record GoogleOIDCConfiguration(
        @Value("oauth2.google.clientId")
        String clientId,
        @Value("oauth2.google.clientSecret")
        String clientSecret,
        @Value("oauth2.google.redirectUri")
        String redirectUri
) {
}
