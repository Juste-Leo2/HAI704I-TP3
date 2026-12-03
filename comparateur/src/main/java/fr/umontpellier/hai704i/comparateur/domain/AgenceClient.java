package fr.umontpellier.hai704i.comparateur.domain;

import java.time.LocalDate;

public interface AgenceClient
{
    ResultatComparaison chercherOffres(AgenceConfig agence, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes);

    ResultatReservationComparateur reserver(AgenceConfig agence, String offreId, String nomClient, String prenomClient, String emailClient, String idempotencyKey);

    ResultatReservationComparateur trouverReservation(AgenceConfig agence, String reservationId);
}
