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
@JsonPropertyOrder({"status","data", "error"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CallbackDTOv2<T> {
	private Status status = Status.SUCCESS;

	private T data;

	public enum Status{ SUCCESS, ERROR}

	public static <T> CallbackDTOv2<T> success(T data, Duration duration){
		return new CallbackDTOv2<T>(Status.SUCCESS, data);
	}

	public static CallbackDTOv2<ErrorDTO> error(String operation, int code, String message, Duration duration){
		return new CallbackDTOv2<>(Status.ERROR, new ErrorDTO(operation, code, message));
	}
}

