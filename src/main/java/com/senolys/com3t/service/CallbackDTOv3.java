package com.senolys.com3t.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.model.dto.ErrorDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"status", "duration_in_seconds","data", "error"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CallbackDTOv3<T> {
	private Status status = Status.SUCCESS;

	private T data;

	private long duration_in_seconds;

	public enum Status{ SUCCESS, ERROR}

	public static <T> CallbackDTOv3<T> success(T data, Duration duration){
		return new CallbackDTOv3<T>(Status.SUCCESS, data, duration.getSeconds());
	}

	public static CallbackDTOv3<ErrorDTO> error(String operation, int code, String message, Duration duration){
		return new CallbackDTOv3<>(Status.ERROR, new ErrorDTO(operation, code, message), duration.getSeconds());
	}
}

