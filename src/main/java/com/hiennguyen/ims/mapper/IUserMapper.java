package com.hiennguyen.ims.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.hiennguyen.ims.dtos.user.RecruiterDTO;
import com.hiennguyen.ims.dtos.user.UserBaseDTO;
import com.hiennguyen.ims.dtos.user.UserCreateUpdateDTO;
import com.hiennguyen.ims.dtos.user.UserInformationDTO;
import com.hiennguyen.ims.dtos.user.UserMasterDTO;
import com.hiennguyen.ims.entities.Department;
import com.hiennguyen.ims.entities.Role;
import com.hiennguyen.ims.entities.User;

@Mapper(componentModel= MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy= ReportingPolicy.IGNORE)
public interface IUserMapper {
    UserMasterDTO toMasterDTO(User entity);

    UserBaseDTO toBaseDTO(User entity);

    RecruiterDTO toRecruiterDTO(User entity);

    User toEntity(UserCreateUpdateDTO dto);

    @Mapping(target= "roles", source= "roles", qualifiedByName="mapRoles")
    @Mapping(target= "departmentName", source= "department", qualifiedByName= "mapDepartmentName")
    UserInformationDTO toInformationDTO(User entity);

    @Mapping(target= "insertedAt", ignore= true)
    @Mapping(target= "updatedAt", ignore= true)
    @Mapping(target= "deletedAt", ignore= true)
    void updateEntity(UserCreateUpdateDTO dto, @MappingTarget User entity);
    
    @Named("mapRoles")
    default Set<String> mapRoles(Set<Role> roles) {
        return roles.stream().map(Role::getName).collect(Collectors.toSet());
    }

    @Named("mapDepartmentName")
    default String mapDepartmentName(Department department) {
        return department.getName();
    }
}
