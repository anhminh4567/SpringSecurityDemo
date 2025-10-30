package demo.security.stateless.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController("Demo controller")
@RequestMapping("")
@Tag(name = "Demo Controller", description = "Demo Controller for Stateless Security Application")
public class DemoController {


    @Operation(
            summary = "Call + return the input value with hello prepend",
            description = "just do stuff")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Valid request with authentication"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid or missing authentication"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    @GetMapping("api/hello-world")
    public ResponseEntity<Object> hello(@RequestParam(required = true)
                                            @Parameter(description = "random input name", example = "john doe")
                                            String anyValue,
                                        HttpServletRequest request,
                                        HttpServletResponse response) {
        SecurityContext secContext = SecurityContextHolder.getContext();
        Authentication auth = secContext.getAuthentication();
        return ResponseEntity.ok("Hello from Stateless Application!, " + anyValue);
    }
    @Operation(
            summary = "Call public endpoint",
            description = "just do stuff")
    @GetMapping("public/hello-world")
    public ResponseEntity<Object> publicHello() {
        SecurityContext secContext = SecurityContextHolder.getContext();
        Authentication auth = secContext.getAuthentication();
        var authorities = auth.getAuthorities();
        var principal = auth.getPrincipal();
        var credentials = auth.getCredentials();
        var detail = auth.getDetails();
        return ResponseEntity.ok("Hello from Public Endpoint!");
    }

    @Operation(
            summary = "Call custom auth endpoint",
            description = "just do stuff")
    @GetMapping("api-custom-auth/hello-world")
    public ResponseEntity<Object> customAuthHello() {
        return ResponseEntity.ok("Hello from Custom Auth Endpoint!");
    }
}
