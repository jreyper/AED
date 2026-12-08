package ies.puesto.juegos.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;

import java.net.URI;

@RestControllerAdvice
public class ValidacionControllerAdvice {
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> validar(ConstraintViolationException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Los parámetros enviados no son válidos");
        problema.setTitle("Solicitud inválida");
        problema.setType(URI.create("about:blank"));
        return ResponseEntity.badRequest().body(problema);
    }
}
