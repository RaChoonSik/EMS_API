package com.uracle.emsapbc.base.dto;

import java.util.HashMap;
import java.util.Map;

import org.json.simple.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DataMap<K, V> {
    private static final long serialVersionUID = 1L;
	private final Map<String, Object> map;
	private ObjectMapper mapper;

    public DataMap() {
        map = new HashMap<String, Object>();
        mapper = new ObjectMapper();
    }

	public DataMap<K, V> put(String key, Object value) {
		map.put(key, value);
		return this;
	}

	public org.json.simple.JSONObject build() throws JsonProcessingException {
        return mapper.convertValue(map, JSONObject.class);
    }

}
