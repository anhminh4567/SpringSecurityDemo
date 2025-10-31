package demo.security.stateless.config.secrets;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@Configuration
public class SecretConfiguration {
    private GoogleOIDCConfiguration googleOIDCconfig;

}
