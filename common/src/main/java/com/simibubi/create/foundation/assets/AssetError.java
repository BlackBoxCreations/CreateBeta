package com.simibubi.create.foundation.assets;

import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.nio.channels.UnresolvedAddressException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import javax.net.ssl.SSLException;

public record AssetError(String place, Reason reason, String detail) {
	public enum Reason {
		OFFLINE,
		REFUSED,
		TIMEOUT,
		SECURITY,
		STATUS,
		SLOW,
		DROPPED,
		WRONG_FILE,
		DISK,
		JAR
	}

	static AssetError of(String host, Throwable error) {
		Throwable cause = error instanceof ExecutionException && error.getCause() != null ? error.getCause() : error;
		if (cause instanceof HttpTimeoutException || cause instanceof TimeoutException) {
			return new AssetError(host, Reason.TIMEOUT, "");
		}
		if (cause instanceof UnknownHostException || cause instanceof ConnectException && cause.getCause() instanceof UnresolvedAddressException) {
			return new AssetError(host, Reason.OFFLINE, "");
		}
		if (cause instanceof ConnectException) {
			return new AssetError(host, Reason.REFUSED, "");
		}
		return new AssetError(host, cause instanceof SSLException ? Reason.SECURITY : Reason.DROPPED, text(cause));
	}

	static AssetError disk(String file, IOException error) {
		return new AssetError(file, Reason.DISK, text(error));
	}

	private static String text(Throwable error) {
		return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
	}
}
