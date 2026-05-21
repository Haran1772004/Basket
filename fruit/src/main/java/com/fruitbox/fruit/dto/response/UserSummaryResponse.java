package com.fruitbox.fruit.dto.response;

import com.fruitbox.fruit.entity.User;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSummaryResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String name;
    private String role;
    private String status;
    private LocalDateTime createdAt;

    public static UserSummaryResponse fromEntity(User user) {
        String name = user.getFirstName() != null
                ? (user.getFirstName() + " " + (user.getLastName() != null ? user.getLastName() : "")).trim()
                : user.getUsername();
        return UserSummaryResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .name(name)
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
