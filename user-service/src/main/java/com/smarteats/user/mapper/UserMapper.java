package com.smarteats.user.mapper;

import com.smarteats.user.dto.UserResponse;
import com.smarteats.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    // Field names match exactly — MapStruct maps them automatically
    // createdAt comes from BaseEntity — MapStruct traverses the hierarchy
    UserResponse toResponse(User user);

    // Map a list in one line
    java.util.List<UserResponse> toResponseList(List<User> users);


}
