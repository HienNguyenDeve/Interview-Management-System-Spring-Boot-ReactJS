package com.hiennguyen.ims.dtos.level;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LevelCreateUpdateDTO {
    @NotBlank(message = "Title is required")
    @Length(min = 2, max = 255, message = "Title must be between 2 and 255 characters")
    private String title;

    @Length(max = 500, message = "Description must be less than 500 characters")
    private String description;
}
