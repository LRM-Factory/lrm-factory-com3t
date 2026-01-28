package com.senolys.com3t.configuration;

import org.springframework.beans.factory.annotation.Autowired;

public class AsyncJobException extends Throwable{

	private final Long jobId;
	private final String message;
	private final String job;

	public AsyncJobException(String message, Throwable cause, Long jobId, String message1, String job) {
		super(message, cause);
		this.jobId = jobId;
		this.message = message1;
		this.job = job;
	}
}
