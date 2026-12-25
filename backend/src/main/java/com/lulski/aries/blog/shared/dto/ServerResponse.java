package com.lulski.aries.blog.shared.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Generic response envelope: either an {@code item} or an {@code error}.
 *
 * @param <T> type of the payload carried in {@code item}
 */
public class ServerResponse<T> {
    private static final Logger logger = LoggerFactory.getLogger(ServerResponse.class);
    private T item;
    private ServerErrorResponse error;

    public ServerResponse() {
    }

    public ServerResponse(T item) {
        this.item = item;
    }

    public ServerResponse(ServerErrorResponse errorResponse) {
        this.error = errorResponse;
    }

    /**
     * SuppressFBWarnings because there is a serialization process that went haywire
     * if errorCopy is
     * used
     *
     * @return
     */
    public ServerErrorResponse getError() {
        // var errorCopy = new ServerErrorResponse(null, null, 0);
        // if (this.error != null) {
        // errorCopy.setDetails(this.error.getDetails());
        // errorCopy.setErrorCode(this.error.getErrorCode());
        // errorCopy.setMessage(this.error.getMessage());
        // logger.info("errorCopy: " + errorCopy.getErrorCode());
        // }
        // return errorCopy;
        logger.info("getError is called ");
        return error;
    }

    public void setError(ServerErrorResponse error) {
        this.error = error;
    }

    public T getItem() {
        return this.item;
    }

    public void setItem(T item) {
        this.item = item;
    }
}
