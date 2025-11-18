package com.hiennguyen.ims.dtos.user;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterDTO extends BaseDTO{
    private String fullName;

    private String username;

    private String email;

    private String phoneNumber;
}
