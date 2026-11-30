package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.Reservation;
import fr.umontpellier.hai704i.hotel.domain.ReservationService;
import fr.umontpellier.hai704i.hotel.domain.ResultatCreation;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController
{
    private final ReservationService service;

    public ReservationController(ReservationService service)
    {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ReservationDto> creer(@Valid @RequestBody CreateReservationRequest req, @RequestHeader("X-Agency-Id") String agencyId, @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey)
    {
        String cle = null;
        if (idempotencyKey != null && !idempotencyKey.isBlank())
        {
            cle = agencyId + ":" + idempotencyKey;
        }

        ResultatCreation resultat = service.creer(req.offreId(), req.nomClient(), req.prenomClient(), req.emailClient(), cle);
        Reservation reservation = resultat.reservation();
        String etag = "\"" + reservation.getVersion() + "\"";

        if (resultat.dejaExistante())
        {
            return ResponseEntity.ok().eTag(etag).body(ReservationDto.from(reservation));
        }

        URI location = URI.create("/api/v1/reservations/" + reservation.getId());
        return ResponseEntity.created(location).eTag(etag).body(ReservationDto.from(reservation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDto> trouver(@PathVariable String id)
    {
        Reservation reservation = service.trouverParId(id);
        String etag = "\"" + reservation.getVersion() + "\"";

        return ResponseEntity.ok()
            .eTag(etag)
            .body(ReservationDto.from(reservation));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationDto> modifier(@PathVariable String id, @RequestHeader(value = "If-Match", required = false) String ifMatch, @Valid @RequestBody UpdateReservationRequest req)
    {
        Reservation reservation = service.modifier(id, req.nomClient(), req.prenomClient(), req.emailClient(), ifMatch);
        String etag = "\"" + reservation.getVersion() + "\"";

        return ResponseEntity.ok()
            .eTag(etag)
            .body(ReservationDto.from(reservation));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> annuler(@PathVariable String id)
    {
        service.annuler(id);
        return ResponseEntity.noContent().build();
    }
}
