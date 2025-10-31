package demo.security.stateless.dtos;

import lombok.*;


public record AuthResponse(String accessToken, String refreshToken) {

}