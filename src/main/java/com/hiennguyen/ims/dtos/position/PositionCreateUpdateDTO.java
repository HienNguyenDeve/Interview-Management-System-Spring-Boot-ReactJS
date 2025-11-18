package com.hiennguyen.ims.dtos.position;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PositionCreateUpdateDTO {
    @NotBlank(message = "Title is required")
    @Length(min = 2, max = 255, message = "Title must be between 2 and 255 characters")
    private String title;

    @Length(max = 500, message = "Description must be less than 500 characters")
    private String description;
}
