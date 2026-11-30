package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.AuthentificationException;
import fr.umontpellier.hai704i.hotel.domain.ConflitException;
import fr.umontpellier.hai704i.hotel.domain.OffreIntrouvableException;
import fr.umontpellier.hai704i.hotel.domain.PreconditionEchoueeException;
import fr.umontpellier.hai704i.hotel.domain.ReservationIntrouvableException;
import fr.umontpellier.hai704i.hotel.domain.ValidationMetierException;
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
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler
{
    @ExceptionHandler({OffreIntrouvableException.class, ReservationIntrouvableException.class})
    public ProblemDetail gererIntrouvable(RuntimeException ex)
    {
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pb.setTitle("Ressource introuvable");
        pb.setType(URI.create("https://hotel.local/errors/not-found"));
        return pb;
    }

    @ExceptionHandler(AuthentificationException.class)
    public ResponseEntity<ProblemDetail> gererAuthentification(AuthentificationException ex)
    {
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        pb.setTitle("Non autorise");
        pb.setType(URI.create("https://hotel.local/errors/unauthorized"));
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .header(HttpHeaders.WWW_AUTHENTICATE, "Agency")
            .body(pb);
    }

    @ExceptionHandler(ValidationMetierException.class)
    public ProblemDetail gererValidationMetier(ValidationMetierException ex)
    {
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), ex.getMessage());
        pb.setTitle("Donnees invalides");
        pb.setType(URI.create("https://hotel.local/errors/unprocessable-entity"));
        return pb;
    }

    @ExceptionHandler(ConflitException.class)
    public ProblemDetail gererConflit(ConflitException ex)
    {
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pb.setTitle("Conflit d'etat");
        pb.setType(URI.create("https://hotel.local/errors/conflict"));
        return pb;
    }

    @ExceptionHandler(PreconditionEchoueeException.class)
    public ProblemDetail gererPreconditionEchouee(PreconditionEchoueeException ex)
    {
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatus.PRECONDITION_FAILED, ex.getMessage());
        pb.setTitle("Precondition echouee");
        pb.setType(URI.create("https://hotel.local/errors/precondition-failed"));
        return pb;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail gererMauvaisType(MethodArgumentTypeMismatchException ex)
    {
        String msg = "Le parametre '" + ex.getName() + "' a un format invalide.";
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
        pb.setTitle("Requete mal formee");
        pb.setType(URI.create("https://hotel.local/errors/bad-request"));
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
        pb.setType(URI.create("https://hotel.local/errors/unprocessable-entity"));
        return ResponseEntity.status(422).body(pb);
    }
}

