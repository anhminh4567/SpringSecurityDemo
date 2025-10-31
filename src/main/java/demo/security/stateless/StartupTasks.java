package demo.security.stateless;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.stereotype.Component;

@Component
@Slf4j

public class StartupTasks {
    @EventListener
    public void onApplicationReadyFirst(ApplicationReadyEvent event) {
        StackWalker walker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
        String currentMethodName = walker.walk(frames -> frames
                .findFirst()
                .map(StackWalker.StackFrame::getMethodName)
                .orElse("UnknownMethod"));
        log.info("Application is ready to serve requests.");
        log.info("take: " + event.getTimeTaken());
        var authManagers = event.getApplicationContext()
                .getBeansOfType(AuthenticationManager.class);
        var authManagerResolvers = event.getApplicationContext()
                .getBeansOfType(AuthenticationManagerResolver.class);
        log.debug("finish run startup of job:  " +currentMethodName );
        // Perform tasks after the application is fully ready
    }
}
