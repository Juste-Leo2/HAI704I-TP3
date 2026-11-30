package fr.umontpellier.hai704i.agence.client;

public record ReservationHotelResponseDto(String id, String offreId, String nomClient, String prenomClient, String emailClient, double prixTotal, String statut){}
