package ru.skillbox.socialnetwork.account.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.skillbox.socialnetwork.account.response.ErrorResponse;

@RestControllerAdvice
@Slf4j
public class HandlerException {

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(AccountNotFoundException.class)
    public ErrorResponse handlerAccountNotFoundException(AccountNotFoundException ex) {
        log.error(ex.getMessage());
        return new ErrorResponse("404", ex.getMessage());
    }
}
