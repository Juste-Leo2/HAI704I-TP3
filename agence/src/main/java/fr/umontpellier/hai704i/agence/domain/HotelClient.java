package fr.umontpellier.hai704i.agence.domain;

import java.time.LocalDate;

public interface HotelClient
{
    ResultatRecherche chercherOffres(
        String ville,
        LocalDate dateDebut,
        LocalDate dateFin,
        Integer nbPersonnes
    );
}
