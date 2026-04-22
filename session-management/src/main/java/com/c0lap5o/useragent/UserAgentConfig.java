package com.c0lap5o.useragent;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
@Component
@PropertySource(value = "classpath:useragent.yml", factory = YamlPropertySourceFactory.class)
@ConfigurationProperties(prefix = "useragent")
@Data
public class UserAgentConfig {
    private Map<String,String> browsers = new HashMap<>();
    private Map<String,String> devices = new HashMap<>();
    private Map<String,String> os = new HashMap<>();
}
