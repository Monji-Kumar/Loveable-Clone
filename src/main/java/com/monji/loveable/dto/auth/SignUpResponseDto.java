package com.monji.loveable.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SignUpResponseDto {
    Long userId;
    String userName;
    String email;
    String phoneNumber;
}
