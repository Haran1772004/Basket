package com.fruitbox.fruit.dto.response;

import com.fruitbox.fruit.entity.User;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDetailResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String role;
    private String status;
    private String deliveryAddress;
    private String city;
    private String postalCode;
    private String preferredDeliveryTime;
    private String joinDate;
    private String lastLogin;
    private String updatedAt;

    public static UserDetailResponse fromEntity(User user) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        
        String joinDate = user.getCreatedAt() != null 
            ? user.getCreatedAt().format(formatter) 
            : "N/A";
        String lastLoginStr = user.getLastLogin() != null 
            ? user.getLastLogin().format(formatter) 
            : "Never";
        String updatedAtStr = user.getUpdatedAt() != null 
            ? user.getUpdatedAt().format(formatter) 
            : "N/A";

        return UserDetailResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .deliveryAddress(user.getDeliveryAddress() != null ? user.getDeliveryAddress() : "Not provided")
                .city(user.getCity() != null ? user.getCity() : "Not provided")
                .postalCode(user.getPostalCode() != null ? user.getPostalCode() : "Not provided")
                .preferredDeliveryTime(user.getPreferredDeliveryTime() != null ? user.getPreferredDeliveryTime() : "Not specified")
                .joinDate(joinDate)
                .lastLogin(lastLoginStr)
                .updatedAt(updatedAtStr)
                .build();
    }
}
