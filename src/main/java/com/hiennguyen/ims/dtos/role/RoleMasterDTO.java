package com.hiennguyen.ims.dtos.role;

import com.hiennguyen.ims.dtos.BaseDTO;
import com.hiennguyen.ims.dtos.MasterDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleMasterDTO extends MasterDTO{
    private String name;

    private String description;
}
