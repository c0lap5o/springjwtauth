package com.c0lap5o.JWTAuthenticationBackend.utils.mapper;

import org.modelmapper.PropertyMap;

import java.lang.reflect.Method;
import java.util.List;

public interface ModelMapperCustomMappingConfig {
    List<PropertyMap<?, ?>> allMappings();

}
