package fr.umontpellier.hai704i.comparateur.domain;

import java.time.LocalDate;

public record OffreComparee(String id, String nomAgence, String nomHotel, String ville, LocalDate dateDebut, LocalDate dateFin, int nbPersonnes, double prix){}
