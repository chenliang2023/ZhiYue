// src/main/java/com/example/demo/vo/UserRegisterResponse.java
package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterResponse {
    private String userId;
    private String username;
    private String email;
    private String avatarUrl;
}
