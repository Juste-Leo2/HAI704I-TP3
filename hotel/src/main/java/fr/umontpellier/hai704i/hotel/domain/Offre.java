package fr.umontpellier.hai704i.hotel.domain;

import java.time.LocalDate;

// Record pour la création automatique des assesseurs
public record Offre(
    String id,
    String nomHotel,
    String ville,
    LocalDate dateDebut,
    LocalDate dateFin,
    int nbPersonnes,
    double prix,
    String photoNom
){}
