package com.billassembly.merchant.api.error;

import com.billassembly.merchant.application.dto.FieldViolation;
import com.billassembly.merchant.application.exceptions.ApiKeyLimitReachedException;
import com.billassembly.merchant.application.exceptions.ApiKeyNotFoundException;
import com.billassembly.merchant.application.exceptions.InvalidApiKeyException;
import com.billassembly.merchant.application.exceptions.MerchantAlreadyExistsException;
import com.billassembly.merchant.application.exceptions.MerchantNotActiveException;
import com.billassembly.merchant.application.exceptions.MerchantNotFoundException;
import com.billassembly.merchant.application.exceptions.MerchantValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String ERROR_DOCS = "https://docs.billassembly.dev/errors/";

    private static final Map<String, String> CONSTRAINT_CODES = Map.of(
            "NotBlank", "required",
            "NotNull", "required",
            "Size", "too_long",
            "Pattern", "invalid_format",
            "Email", "invalid_format",
            "EnumCode", "invalid_value");

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail onInvalidBody(MethodArgumentNotValidException e) {
        List<FieldViolation> errors = e.getBindingResult().getFieldErrors().stream()
                .map(ApiExceptionHandler::toViolation)
                .sorted(Comparator.comparing(FieldViolation::field))
                .toList();
        return problem(HttpStatus.BAD_REQUEST, "validation_error", "Invalid request",
                "One or more fields are invalid.", errors);
    }

    @ExceptionHandler(MerchantValidationException.class)
    ProblemDetail onRuleBroken(MerchantValidationException e) {
        return problem(HttpStatus.BAD_REQUEST, e.code(), "Invalid request",
                "GSTIN, PAN and state_code don't agree.", e.violations());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail onUnreadableBody(HttpMessageNotReadableException e) {
        return problem(HttpStatus.BAD_REQUEST, "validation_error", "Invalid request",
                "The body is not valid JSON, has a field of the wrong type, or has an unknown field.", null);
    }

    @ExceptionHandler(MerchantAlreadyExistsException.class)
    ProblemDetail onDuplicate(MerchantAlreadyExistsException e) {
        return problem(HttpStatus.CONFLICT, "merchant_already_exists", "Merchant already exists",
                e.getMessage() + ".", null);
    }

    @ExceptionHandler({MerchantNotFoundException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail onMerchantNotFound(Exception e) {
        return problem(HttpStatus.NOT_FOUND, "merchant_not_found", "Merchant not found",
                "No merchant exists with this id.", null);
    }

    @ExceptionHandler(MerchantNotActiveException.class)
    ProblemDetail onMerchantNotActive(MerchantNotActiveException e) {
        return problem(HttpStatus.CONFLICT, "merchant_not_active", "Merchant not active",
                e.getMessage() + ".", null);
    }

    @ExceptionHandler(ApiKeyLimitReachedException.class)
    ProblemDetail onApiKeyLimitReached(ApiKeyLimitReachedException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "api_key_limit_reached", "API key limit reached",
                e.getMessage() + ". Revoke one before creating another.", null);
    }

    @ExceptionHandler(ApiKeyNotFoundException.class)
    ProblemDetail onApiKeyNotFound(ApiKeyNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "api_key_not_found", "API key not found",
                e.getMessage() + ".", null);
    }

    @ExceptionHandler(InvalidApiKeyException.class)
    ProblemDetail onInvalidApiKey(InvalidApiKeyException e) {
        return problem(HttpStatus.UNAUTHORIZED, "invalid_api_key", "Invalid API key",
                e.getMessage() + ".", null);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail onUnexpected(Exception e) {
        log.error("Unhandled error", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Internal error",
                "Something went wrong on our side.", null);
    }

    private static FieldViolation toViolation(FieldError error) {
        String code = CONSTRAINT_CODES.getOrDefault(error.getCode(), "invalid_value");
        return new FieldViolation(toSnakeCase(error.getField()), code, error.getDefaultMessage());
    }

    static String toSnakeCase(String path) {
        return path.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    private static ProblemDetail problem(HttpStatus status, String code, String title, String detail,
                                         List<FieldViolation> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(ERROR_DOCS + code));
        problem.setTitle(title);
        problem.setProperty("code", code);
        if (errors != null && !errors.isEmpty()) {
            problem.setProperty("errors", errors);
        }
        return problem;
    }
}
