package com.hiennguyen.ims.dtos.department;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DepartmentBaseDTO extends BaseDTO{
    private String name;
}
