package com.desmond.mapeventsapp.configuration;

import com.desmond.mapeventsapp.configuration.properties.FileStorageProperties;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableAutoConfiguration
@EnableConfigurationProperties(value = FileStorageProperties.class)
public class TestPropertiesLoader
{

}
