package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.Reservation;

public record ReservationDto(
    String id,
    String offreId,
    String nomClient,
    String prenomClient,
    String emailClient,
    double prixTotal,
    String statut
)
{
    public static ReservationDto from(Reservation reservation)
    {
        return new ReservationDto(
            reservation.getId(),
            reservation.getOffreId(),
            reservation.getNomClient(),
            reservation.getPrenomClient(),
            reservation.getEmailClient(),
            reservation.getPrixTotal(),
            reservation.getStatut()
        );
    }
}
