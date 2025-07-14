package com.schedula.schedulaserver.auth.mapper;

import com.schedula.schedulaserver.auth.role.Role;
import org.mapstruct.Mapper;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper
public interface RoleMapper {
    default Set<String> map(Set<Role> roles) {
        if (roles == null) return Set.of();
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}
