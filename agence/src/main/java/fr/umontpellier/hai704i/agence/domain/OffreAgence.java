package fr.umontpellier.hai704i.agence.domain;

import java.time.LocalDate;

public record OffreAgence(
    String id,
    String nomHotel,
    String ville,
    LocalDate dateDebut,
    LocalDate dateFin,
    int nbPersonnes,
    double prix,
    String photoUrl
){}
