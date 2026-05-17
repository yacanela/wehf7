package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.model.House;

public class HouseJacksonService {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static String houseToJson(House house) throws JsonProcessingException {
        if (house == null) throw new IllegalArgumentException("House не может быть null");
        return MAPPER.writeValueAsString(house);
    }

    public static House jsonToHouse(String json) throws JsonProcessingException {
        if (json == null || json.isBlank()) throw new IllegalArgumentException("JSON не может быть пустым");
        return MAPPER.readValue(json, House.class);
    }
}
