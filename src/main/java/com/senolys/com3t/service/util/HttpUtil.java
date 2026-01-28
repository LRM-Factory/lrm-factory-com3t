package com.senolys.com3t.service.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class HttpUtil {

	private final static Logger logger = LoggerFactory.getLogger(HttpUtil.class);

	private static final OkHttpClient client = new OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS)
			.writeTimeout(30, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build();


	/**
	 * Create a POST request with the Object data as its body and sends it to the specified URL
	 * @param url
	 * @param data
	 * @return
	 */
	public static boolean post(String url, Object data){
		ObjectMapper objectMapper = new ObjectMapper();
		String content;
		Response response;
		try {
			content = objectMapper.writeValueAsString(data);
			logger.info("[COMET] - info: send post with data "+StringUtils.left(content, 2048));
			MediaType mediaType = MediaType.parse("application/json;charset=utf-8");
			RequestBody body = RequestBody.create(content, mediaType);
			Request request = new Request.Builder().url(url).post(body)
					.header("Content-Type", "application/json").build();
			response = client.newCall(request).execute();
		} catch (IOException e) {
			logger.info("[COM3T] Warning: Couldn't send post request to "+url
					+" with data: "+data);
			return false;
		}
		response.close();
		return response.isSuccessful();
	}
}
