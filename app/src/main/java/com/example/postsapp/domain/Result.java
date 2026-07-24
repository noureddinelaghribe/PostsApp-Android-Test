package com.example.postsapp.domain;

/**
 * A minimal "sealed-class-like" result wrapper for UI state.
 * Java 8 has no real sealed classes, so this uses a private constructor +
 * static factories to constrain instances to exactly these three variants:
 * Loading, Success, and Error.
 *
 * @param <T> the type of data carried by a Success result
 */
public abstract class Result<T> {

    private Result() {
    }

    /** A fetch is currently in progress. */
    public static <T> Result<T> loading() {
        return new Loading<>();
    }

    /** A fetch completed successfully, carrying {@code data}. */
    public static <T> Result<T> success(T data) {
        return new Success<>(data);
    }

    /** A fetch failed with a human-readable {@code message}. */
    public static <T> Result<T> error(String message) {
        return new Error<>(message);
    }

    /** Variant representing an in-flight fetch; carries no data. */
    public static final class Loading<T> extends Result<T> {
    }

    /** Variant representing a successful fetch. */
    public static final class Success<T> extends Result<T> {
        private final T data;

        private Success(T data) {
            this.data = data;
        }

        /** The data returned by the successful fetch. */
        public T getData() {
            return data;
        }
    }

    /** Variant representing a failed fetch. */
    public static final class Error<T> extends Result<T> {
        private final String message;

        private Error(String message) {
            this.message = message;
        }

        /** Human-readable description of what went wrong. */
        public String getMessage() {
            return message;
        }
    }
}
