package com.senolys.com3t.service.util;

import org.json.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JSONUtil {
	
	/**
	 * Create a pretty JSON String from any POJO
	 * @param object
	 * @return
	 */
	public static String prettyJson(Object object){
		
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			String jsonString = objectMapper.writeValueAsString(object);
			JSONObject prettyJson = new JSONObject(jsonString);
			return prettyJson.toString(4);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		
		return null;
		
	}

}
