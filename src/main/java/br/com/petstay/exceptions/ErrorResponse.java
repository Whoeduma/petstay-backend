package br.com.petstay.exceptions;

import java.util.List;

public class ErrorResponse {

    private Integer errorCode;
    private Integer statusCode;
    private String userMessage;
    private String developerMessage;
    private String exceptionMessage;
    private List<String> details;

    public ErrorResponse(Integer errorCode, Integer statusCode, String userMessage,
                         String developerMessage, String exceptionMessage, List<String> details) {
        this.errorCode = errorCode;
        this.statusCode = statusCode;
        this.userMessage = userMessage;
        this.developerMessage = developerMessage;
        this.exceptionMessage = exceptionMessage;
        this.details = details;
    }

    public Integer getErrorCode() {
        return errorCode;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public String getDeveloperMessage() {
        return developerMessage;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public List<String> getDetails() {
        return details;
    }
}
