package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.seguridad.AccesoDenegadoException;
import com.techsolutions.plataforma.seguridad.CredencialesInvalidasException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte las excepciones del dominio en respuestas HTTP con un mensaje claro. */
@RestControllerAdvice
public class ManejadorErrores {
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> datos(RuntimeException e) { return error(HttpStatus.BAD_REQUEST, e); }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<Map<String, String>> estado(RuntimeException e) { return error(HttpStatus.CONFLICT, e); }

    @ExceptionHandler(CredencialesInvalidasException.class)
    ResponseEntity<Map<String, String>> credenciales(RuntimeException e) { return error(HttpStatus.UNAUTHORIZED, e); }

    @ExceptionHandler(AccesoDenegadoException.class)
    ResponseEntity<Map<String, String>> acceso(RuntimeException e) { return error(HttpStatus.FORBIDDEN, e); }

    private ResponseEntity<Map<String, String>> error(HttpStatus s, RuntimeException e) {
        return ResponseEntity.status(s).body(Map.of("error", e.getMessage() == null ? s.getReasonPhrase() : e.getMessage()));
    }
}
