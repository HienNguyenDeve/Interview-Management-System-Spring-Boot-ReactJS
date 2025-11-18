package com.hiennguyen.ims.services.interfaces;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.hiennguyen.ims.dtos.user.ChangePasswordDTO;
import com.hiennguyen.ims.dtos.user.ProfileUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserBaseDTO;
import com.hiennguyen.ims.dtos.user.UserCreateUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserInformationDTO;
import com.hiennguyen.ims.dtos.user.UserMasterDTO;
import com.hiennguyen.ims.dtos.user.UserSearchDTO;

public interface IUserService {
    List<UserBaseDTO> findAll();

    List<UserMasterDTO> findByKeyword(String keyword);

    Page<UserMasterDTO> search(UserSearchDTO searchDTO);

    UserMasterDTO findById(String id);

    UserMasterDTO create(UserCreateUpdateDTO userDTO);

    UserMasterDTO update(UUID id, UserCreateUpdateDTO userDTO);

    boolean delete(UUID id);

    UserInformationDTO updateProfile(ProfileUpdateDTO request);

    boolean changePassword(ChangePasswordDTO request);

    boolean toggleActiveStatus(UUID id, boolean isActive);
}
