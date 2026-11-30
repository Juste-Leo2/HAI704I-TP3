package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.Reservation;
import fr.umontpellier.hai704i.hotel.domain.ReservationService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    public ResponseEntity<ReservationDto> creer(@Valid @RequestBody CreateReservationRequest req)
    {
        Reservation reservation = service.creer(req.offreId(), req.nomClient(), req.prenomClient(), req.emailClient());

        URI location = URI.create("/api/v1/reservations/" + reservation.getId());
        String etag = "\"" + reservation.getVersion() + "\"";

        return ResponseEntity.created(location)
            .eTag(etag)
            .body(ReservationDto.from(reservation));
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
}
