package fr.umontpellier.hai704i.agence.web;

import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class AgenceExceptionHandler extends ResponseEntityExceptionHandler
{
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail gererMauvaisType(MethodArgumentTypeMismatchException ex)
    {
        String msg = "Le parametre '" + ex.getName() + "' a un format invalide.";
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
        pb.setTitle("Requete mal formee");
        pb.setType(URI.create("https://agence.local/errors/bad-request"));
        return pb;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    )
    {
        String details = "";
        for (int i = 0; i < ex.getBindingResult().getFieldErrors().size(); i++)
        {
            FieldError err = ex.getBindingResult().getFieldErrors().get(i);
            if (i > 0)
            {
                details = details + "; ";
            }
            details = details + err.getField() + ": " + err.getDefaultMessage();
        }

        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), details);
        pb.setTitle("Validation echouee");
        pb.setType(URI.create("https://agence.local/errors/unprocessable-entity"));
        return ResponseEntity.status(422).body(pb);
    }
}
