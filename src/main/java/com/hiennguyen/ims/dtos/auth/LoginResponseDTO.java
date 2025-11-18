package com.hiennguyen.ims.dtos.auth;

import com.hiennguyen.ims.dtos.user.UserInformationDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {
    private String accessToken;
    private UserInformationDTO user;
}
