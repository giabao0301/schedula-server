package com.schedula.schedulaserver.user.mapper;

import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;
import com.schedula.schedulaserver.auth.mapper.RoleMapper;
import com.schedula.schedulaserver.user.User;
import com.schedula.schedulaserver.user.dto.response.UserProfileResponse;
import org.mapstruct.Mapper;

@Mapper(uses = {RoleMapper.class})
public interface UserMapper {
    UserProfileResponse toUserProfileResponse(User user);

    User toUser(RegistrationRequest request);
}
