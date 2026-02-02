package com.c0lap5o.JWTAuthenticationBackend.mapper;

import com.c0lap5o.JWTAuthenticationBackend.dto.UserDto;
import com.c0lap5o.JWTAuthenticationBackend.entities.User;
import com.c0lap5o.JWTAuthenticationBackend.utils.mapper.AbstractModelMapperCustomMappingConfig;
import org.modelmapper.PropertyMap;
import org.springframework.stereotype.Component;

@Component
public class UserModelMapperConfig extends AbstractModelMapperCustomMappingConfig {


    public PropertyMap<User, UserDto> userToUserDtoMap() {
        return new PropertyMap<User, UserDto>() {
            @Override
            protected void configure() {
                map().setId(source.getId());
                map().setUsername(source.getUsername());
                map().setEmail(source.getEmail());
                map().setRoles(source.getRoles());
                map().setLocked(source.getLocked());
                map().setEnabled(source.getEnabled());
                map().setCreated(source.getCreated());
                map().setLastLogin(source.getLastLogin());
                map().setPassword(source.getPassword());
            }
        };
    }

}
