package fr.umontpellier.hai704i.comparateur.client;

public record ReservationAgenceResponseDto(String id, String offreId, String nomClient, String prenomClient, String emailClient, double prixTotal, String statut){}
