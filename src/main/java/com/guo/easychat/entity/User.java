package com.guo.easychat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 */

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    
    private Long id;

    private String phoneNumber;
    
    private String email;
    
    private String passwordHash;
    
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;


}

