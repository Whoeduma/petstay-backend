package br.com.petstay.exceptions;

import java.util.ArrayList;

public class DefaultExceptionHandler extends Exception {

    private final ErrorResponse errorResponse;

    public DefaultExceptionHandler(Integer httpCode, String userMessage) {
        super(userMessage);
        this.errorResponse = new ErrorResponse(null, httpCode, userMessage, null, null, new ArrayList<>());
    }

    public ErrorResponse getErrorResponse() {
        return errorResponse;
    }
}
