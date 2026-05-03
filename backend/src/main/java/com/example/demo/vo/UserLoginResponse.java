// src/main/java/com/example/demo/vo/UserLoginResponse.java
package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginResponse {
    private String userId;
    private String username;
    private String email;
    private String avatarUrl;
    private String token;
}
