package demo.security.stateless.config;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.util.function.Supplier;

public class CustomAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext object) {
        Authentication auth = authentication.get();
        var claims = auth.getAuthorities();
        var principal = auth.getPrincipal();
        var credentials = auth.getCredentials();
        if (auth.isAuthenticated())
            return new AuthorizationDecision(true);
        else
            return new AuthorizationDecision(false);
    }

    // Implement custom authorization logic here
}
