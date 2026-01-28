package com.senolys.com3t.service.util;

import java.util.concurrent.Semaphore;

public class DataLoaderToken {

	private static  DataLoaderToken instance = null;

	private final Semaphore semaphore;

	public static DataLoaderToken getInstance(){
		if(instance == null){
			instance = new DataLoaderToken();
		}
		return instance;
	}

	private DataLoaderToken(){
		semaphore = new Semaphore(1);
	}


	/**
	 * Acquires a token from this semaphore, only if one is available at the
	 * time of invocation.
	 *
	 * <p>Acquires a token, if one is available and returns immediately,
	 * with the value {@code true},
	 * reducing the number of available tokens by one.
	 *
	 * <p>If no token is available then this method will return
	 * immediately with the value {@code false}.
	 *
	 *
	 * @return {@code true} if a token was acquired and {@code false}
	 *         otherwise
	 */
	public boolean tryGetToken() throws InterruptedException {
		return semaphore.tryAcquire();
	}

	/**
	 * Releases a token, returning it to the semaphore.
	 *
	 * <p>Releases a token, increasing the number of available tokens by
	 * one.  If any threads are trying to acquire a token, then one is
	 * selected and given the token that was just released.  That thread
	 * is (re)enabled for thread scheduling purposes.
	 *
	 * <p>There is no requirement that a thread that releases a token must
	 * have acquired that token by calling {@link #tryGetToken()}.
	 * Correct usage of a semaphore is established by programming convention
	 * in the application.
	 */
	public void releaseToken(){
		semaphore.release();
	}

}
