package com.hiennguyen.ims.dtos.user;

import java.util.Set;
import java.util.UUID;

import com.hiennguyen.ims.dtos.SearchDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchDTO extends SearchDTO{
    private UUID departmentId;

    private Set<UUID> roleIds;

    private Boolean gender;

    private Boolean active;
}
