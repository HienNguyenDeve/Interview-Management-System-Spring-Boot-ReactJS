package com.hiennguyen.ims.dtos.level;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LevelDTO extends BaseDTO{
    private String title;

    private String description;
}
