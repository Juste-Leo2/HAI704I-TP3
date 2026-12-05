package fr.umontpellier.hai704i.agence.domain;

import java.time.LocalDate;

public interface HotelClient
{
    ResultatRecherche chercherOffres(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes);

    ResultatRecherche chercherOffres(String hotelId, String hotelUrl, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes);

    ResultatReservationAgence reserver(String hotelUrl, String offreId, String nomClient, String prenomClient, String emailClient, String idempotencyKey);

    ResultatReservationAgence trouverReservation(String hotelUrl, String reservationId);
}
