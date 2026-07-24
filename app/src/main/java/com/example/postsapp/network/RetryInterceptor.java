package com.example.postsapp.network;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Response;

/**
 * Retries a failed request up to {@link #MAX_RETRIES} times with a short
 * backoff, to smooth over transient network hiccups (e.g. flaky mobile data).
 */
public class RetryInterceptor implements Interceptor {

    private static final int MAX_RETRIES = 2;
    private static final long BACKOFF_MS = 500;

    /** Retries up to {@link #MAX_RETRIES} times, waiting longer between each attempt. */
    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        okhttp3.Request request = chain.request();
        IOException lastException = null;

        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                return chain.proceed(request);
            } catch (IOException e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    try {
                        Thread.sleep(BACKOFF_MS * (attempt + 1));
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        throw lastException;
    }
}
