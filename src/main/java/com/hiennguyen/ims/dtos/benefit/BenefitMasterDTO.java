package com.hiennguyen.ims.dtos.benefit;

import com.hiennguyen.ims.dtos.MasterDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BenefitMasterDTO extends MasterDTO{
    private String title;

    private String description;
}
