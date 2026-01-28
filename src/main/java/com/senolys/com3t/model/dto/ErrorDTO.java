package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"code", "operation", "message"})
public class ErrorDTO {
	private final String operation;

	private final int code;

	private final String message;

	public ErrorDTO(String operation, int code, String message) {
		this.operation = operation;
		this.code = code;
		this.message = message;
	}
}
