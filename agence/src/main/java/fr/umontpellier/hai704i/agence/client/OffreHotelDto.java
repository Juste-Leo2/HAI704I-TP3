package fr.umontpellier.hai704i.agence.client;

import java.time.LocalDate;

public record OffreHotelDto(
    String id,
    String nomHotel,
    String ville,
    LocalDate dateDebut,
    LocalDate dateFin,
    int nbPersonnes,
    double prix,
    String photoUrl
){}
