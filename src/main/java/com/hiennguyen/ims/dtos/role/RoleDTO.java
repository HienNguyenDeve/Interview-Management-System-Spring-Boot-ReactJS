package com.hiennguyen.ims.dtos.role;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RoleDTO extends BaseDTO{
    private String name;

    private String description;
}
