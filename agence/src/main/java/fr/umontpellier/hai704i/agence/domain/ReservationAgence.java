package fr.umontpellier.hai704i.agence.domain;

public record ReservationAgence(String id, String offreId, String nomClient, String prenomClient, String emailClient, double prixTotal, String statut){}
