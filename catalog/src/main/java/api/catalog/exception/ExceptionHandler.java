package api.catalog.exception;

import api.catalog.controller.response.ErrorResponse;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(basePackages = "api.catalog.controller")
public class ExceptionHandler {
    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> notFound(RegistroNaoEncontradoException exception) {
        return error(404, exception.getMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> invalidBody(MethodArgumentNotValidException exception) {
        var fieldError = exception.getBindingResult().getFieldError();
        if (fieldError != null && fieldError.isBindingFailure()) {
            return error(400, "Valor inválido para o campo " + fieldError.getField() + ".");
        }
        return error(400, exception.getBindingResult().getAllErrors().getFirst().getDefaultMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> invalidParameter(HandlerMethodValidationException exception) {
        String message = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage)
                .findFirst().orElse("Parâmetro inválido.");
        return error(400, message);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> missingHeader(MissingRequestHeaderException exception) {
        return error(400, exception.getHeaderName() + " é obrigatório.");
    }

    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> invalidType(MethodArgumentTypeMismatchException exception) {
        return error(400, exception.getName() + " deve ser um número inteiro.");
    }

    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> unreadableBody(HttpMessageNotReadableException exception) {
        return error(400, "Corpo JSON ausente ou inválido.");
    }

    @org.springframework.web.bind.annotation.ExceptionHandler
    public ResponseEntity<ErrorResponse> unexpected(Exception exception) {
        return error(500, "Erro interno do servidor.");
    }

    private ResponseEntity<ErrorResponse> error(int status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, message));
    }
}
