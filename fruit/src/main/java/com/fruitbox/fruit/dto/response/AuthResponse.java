package com.fruitbox.fruit.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String accessToken;
    private String refreshToken;
    @lombok.Builder.Default
    private String tokenType = "Bearer";
    private Long expiresIn;
    private UserResponse user;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class UserResponse implements Serializable {

        private static final long serialVersionUID = 1L;
        private Long id;
        private String username;
        private String email;
        private String phone;
        private String firstName;
        private String lastName;
        private String role;
        private String status;
        private String deliveryAddress;
        private String city;
        private String postalCode;
    }
}
