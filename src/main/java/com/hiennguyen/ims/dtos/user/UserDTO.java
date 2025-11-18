package com.hiennguyen.ims.dtos.user;

import java.util.Date;

import com.hiennguyen.ims.dtos.BaseDTO;
import com.hiennguyen.ims.dtos.department.DepartmentDTO;
import com.hiennguyen.ims.dtos.role.RoleDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserDTO extends BaseDTO{
    private String fullName;

    private String username;

    private String email;

    private String phoneNumber;

    private Date dateOfBirth;

    private boolean isActive;

    private boolean gender;

    private String address;

    private String note;

    private DepartmentDTO department;

    private RoleDTO role;
}
