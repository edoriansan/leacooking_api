package com.leacooking.LeaCooking.api.config.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

import static org.springframework.http.HttpStatus.*;

@Getter
@RequiredArgsConstructor
public enum ErrorEnum implements Serializable {

    ///// Defaults /////
    E400(BAD_REQUEST, "Please check your input."),
    E401(UNAUTHORIZED, "Unable to authenticate you. %n%s"),
    E403(FORBIDDEN, "You are not allowed to perform this action. %n%s"),
    E500(INTERNAL_SERVER_ERROR, "An unexpected error occurred. %n%s"),
    E404(NOT_FOUND, "%s does not exist"),

    ;

    private final HttpStatus status;
    private final String description;

}
