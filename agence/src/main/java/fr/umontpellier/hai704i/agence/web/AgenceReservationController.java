package fr.umontpellier.hai704i.agence.web;

import fr.umontpellier.hai704i.agence.domain.AgenceService;
import fr.umontpellier.hai704i.agence.domain.ResultatReservationAgence;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reservations")
public class AgenceReservationController
{
    private final AgenceService service;

    public AgenceReservationController(AgenceService service)
    {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> creer(@Valid @RequestBody CreateReservationAgenceRequest req, @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey)
    {
        ResultatReservationAgence resultat = service.reserver(req.offreId(), req.nomClient(), req.prenomClient(), req.emailClient(), idempotencyKey);

        if (resultat.reservation() == null)
        {
            return reponseErreurAmont(resultat.statutHttp(), resultat.messageErreur());
        }

        if (resultat.dejaExistante())
        {
            return ResponseEntity.ok(resultat.reservation());
        }

        URI location = URI.create("/api/v1/reservations/" + resultat.reservation().id());
        return ResponseEntity.created(location).body(resultat.reservation());
    }

    @GetMapping("/{idComposite}")
    public ResponseEntity<?> trouver(@PathVariable String idComposite)
    {
        ResultatReservationAgence resultat = service.trouverReservation(idComposite);

        if (resultat.reservation() == null)
        {
            return reponseErreurAmont(resultat.statutHttp(), resultat.messageErreur());
        }

        return ResponseEntity.ok(resultat.reservation());
    }

    private ResponseEntity<ProblemDetail> reponseErreurAmont(int statutHotel, String message)
    {
        // Une erreur 5xx (hors 504 timeout) ou 401 cote hotel est traduite en 502 Bad Gateway
        int statutAgence = (statutHotel == 401 || (statutHotel >= 500 && statutHotel != 504)) ? 502 : statutHotel;
        ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(statutAgence), message);
        return ResponseEntity.status(statutAgence).body(pb);
    }
}
