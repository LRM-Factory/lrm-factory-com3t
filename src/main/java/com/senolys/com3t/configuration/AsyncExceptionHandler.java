package com.senolys.com3t.configuration;

import com.senolys.com3t.service.JobStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Method;

public class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {


	@Autowired
	private JobStatusService service;

	private final Logger logger = LoggerFactory.getLogger(AsyncExceptionHandler.class);

	@Override
	public void handleUncaughtException(Throwable ex, Method method, Object... params) {
		logger.error("Unexpected asynchronous exception at : "
				+ method.getDeclaringClass().getName() + "." + method.getName(), ex);
	}
}
