package com.senolys.com3t.service;

import com.senolys.com3t.model.dto.ErrorDTO;
import com.senolys.com3t.service.util.HttpUtil;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

public class CallbackHandler{

	public static void sendError(String operation, ApiVersion version, Throwable th, String url, long startTime){
		long endTime = System.currentTimeMillis();
		Duration took = Duration.of(endTime - startTime, ChronoUnit.MILLIS);

		switch (version){
			case V1 -> {
				// do nothing
			}
			case V2 -> {
				CallbackDTOv2<ErrorDTO> cb =
						CallbackDTOv2.error(operation, 500, ExceptionUtils.getMessage(th), took);
				HttpUtil.post(url, cb);
			}
			case V3 -> {
				CallbackDTOv3<ErrorDTO> cb =
						CallbackDTOv3.error(operation, 500, ExceptionUtils.getMessage(th), took);
				HttpUtil.post(url, cb);
			}
		}
	}

	public static void sendSuccess(ApiVersion version, Object payload, String url, long startTime){
		long endTime = System.currentTimeMillis();
		Duration took = Duration.of(endTime - startTime, ChronoUnit.MILLIS);

		switch (version){
			case V1 -> {
				// do nothing
			}
			case V2 -> {
				CallbackDTOv2<Object> cb =
						CallbackDTOv2.success(payload, took);
				HttpUtil.post(url, cb);
			}
			case V3 -> {
				CallbackDTOv3<Object> cb =
						CallbackDTOv3.success(payload, took);
				HttpUtil.post(url, cb);
			}
		}
	}

}