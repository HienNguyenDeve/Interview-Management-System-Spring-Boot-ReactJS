package com.hiennguyen.ims.dtos.interview;

import com.hiennguyen.ims.dtos.BaseDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InterviewBaseDTO extends BaseDTO{
    private String title;

    private String note;
}
