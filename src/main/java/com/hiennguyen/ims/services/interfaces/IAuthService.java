package com.hiennguyen.ims.services.interfaces;

import com.hiennguyen.ims.dtos.auth.ChangePasswordRequestDTO;
import com.hiennguyen.ims.dtos.auth.ResetPasswordRequestDTO;
import com.hiennguyen.ims.dtos.auth.ValidateResetPasswordTokenRequestDTO;
import com.hiennguyen.ims.dtos.user.UserInformationDTO;

public interface IAuthService {
    boolean existsByUsername(String username);

    UserInformationDTO getUserInformationDTO(String username);

    boolean requestResetPassword(ResetPasswordRequestDTO request);

    boolean validateResetPasswordToken(ValidateResetPasswordTokenRequestDTO request);

    boolean changePassword(ChangePasswordRequestDTO request);
}
