package com.hiennguyen.ims.dtos.candidate;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidateBaseDTO extends BaseDTO{
    private String fullName;

    private String email;
}
