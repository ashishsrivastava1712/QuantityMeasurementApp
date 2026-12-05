package com.quantitymeasurement.config;

import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.xml.JacksonXmlHttpMessageConverter;

import static org.junit.jupiter.api.Assertions.*;

class XmlConfigurationTest {

    @Test
    void testJacksonXmlHttpMessageConverterBeanIsCreated() {
        XmlConfiguration configuration = new XmlConfiguration();
        JacksonXmlHttpMessageConverter converter =
                configuration.jacksonXmlHttpMessageConverter();

        assertNotNull(converter);
    }

    @Test
    void testSupportsXmlMediaTypes() {
        XmlConfiguration configuration = new XmlConfiguration();
        JacksonXmlHttpMessageConverter converter =
                configuration.jacksonXmlHttpMessageConverter();

        assertTrue(converter.canWrite(QuantityDTO.class, MediaType.APPLICATION_XML));
        assertTrue(converter.canRead(QuantityDTO.class, MediaType.APPLICATION_XML));
        assertTrue(converter.canWrite(QuantityMeasurementEntity.class, MediaType.TEXT_XML));
        assertTrue(converter.canRead(QuantityMeasurementEntity.class, MediaType.TEXT_XML));
    }

    @Test
    void testDoesNotClaimJsonMediaType() {
        XmlConfiguration configuration = new XmlConfiguration();
        JacksonXmlHttpMessageConverter converter =
                configuration.jacksonXmlHttpMessageConverter();

        assertFalse(converter.canWrite(QuantityDTO.class, MediaType.APPLICATION_JSON));
    }
}
