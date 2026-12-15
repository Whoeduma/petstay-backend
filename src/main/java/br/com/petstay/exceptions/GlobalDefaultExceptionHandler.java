package br.com.petstay.exceptions;

import org.springframework.beans.TypeMismatchException;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
public class GlobalDefaultExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(DefaultExceptionHandler.class)
    public ResponseEntity<ErrorResponse> tratarExcecaoDeNegocio(DefaultExceptionHandler ex) {
        ErrorResponse error = ex.getErrorResponse();
        return ResponseEntity.status(error.getStatusCode()).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> tratarExcecaoInesperada(Exception ex) {
        ErrorResponse error = new ErrorResponse(
                null,
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Operação inválida! Ocorreu um erro ao executar a operação.",
                ex.toString(),
                NestedExceptionUtils.getMostSpecificCause(ex).getMessage(),
                new ArrayList<>());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        List<String> details = new ArrayList<>();
        for (FieldError erroDoCampo : ex.getBindingResult().getFieldErrors()) {
            details.add(erroDoCampo.getDefaultMessage());
        }

        ErrorResponse error = new ErrorResponse(
                null,
                HttpStatus.BAD_REQUEST.value(),
                "Operação inválida! Existem campos inválidos ou não preenchidos.",
                null,
                null,
                details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        ErrorResponse error = new ErrorResponse(
                null,
                HttpStatus.BAD_REQUEST.value(),
                "Operação inválida! Os dados enviados estão em formato inválido.",
                null,
                null,
                new ArrayList<>());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
                                                        HttpStatusCode status, WebRequest request) {
        List<String> details = new ArrayList<>();
        details.add("O valor '" + ex.getValue() + "' não é válido para o campo '" + ex.getPropertyName() + "'.");

        ErrorResponse error = new ErrorResponse(
                null,
                HttpStatus.BAD_REQUEST.value(),
                "Operação inválida! Os dados enviados estão em formato inválido.",
                null,
                null,
                details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
