package com.c0lap5o.JWTAuthenticationBackend.utils.mapper;

import org.modelmapper.PropertyMap;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class AbstractModelMapperCustomMappingConfig implements ModelMapperCustomMappingConfig{

    public List<PropertyMap<?, ?>> allMappings() {
        List<Method>  mappingMethods = Stream.of(this.getClass().getDeclaredMethods())
                .filter(method -> method.getReturnType() == PropertyMap.class)
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .collect(Collectors.toList());
        if(mappingMethods.isEmpty()){
            return List.of();
        }
        return mappingMethods.stream().
                map(method -> (PropertyMap<?, ?>) invokeMethod(method)).
                collect(Collectors.toList());
    }

    private Object invokeMethod(Method method) {
        try {
            return method.invoke(this);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke mapping method: " + method.getName(), e);
        }
    }
}
