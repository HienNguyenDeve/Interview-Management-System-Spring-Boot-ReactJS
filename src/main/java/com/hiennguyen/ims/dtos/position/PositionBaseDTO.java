package com.hiennguyen.ims.dtos.position;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PositionBaseDTO extends BaseDTO{
    private String title;

    private String description;
}
