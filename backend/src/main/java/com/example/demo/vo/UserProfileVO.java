// src/main/java/com/example/demo/vo/UserProfileVO.java
package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileVO {
    private String userId;
    private String username;
    private String email;
    private String avatarUrl;
    private LocalDateTime createdAt;
}
