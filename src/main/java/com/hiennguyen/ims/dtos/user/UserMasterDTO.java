package com.hiennguyen.ims.dtos.user;

import java.util.Date;
import java.util.Set;

import com.hiennguyen.ims.dtos.MasterDTO;
import com.hiennguyen.ims.dtos.department.DepartmentDTO;
import com.hiennguyen.ims.dtos.role.RoleDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserMasterDTO extends MasterDTO{
    private String fullName;

    private String username;

    private String email;

    private String phoneNumber;

    private Date dateOfBirth;

    private boolean isActive;

    private boolean gender;

    private String avatar;

    private String address;

    private String note;

    private DepartmentDTO department;

    private Set<RoleDTO> roles;
}
