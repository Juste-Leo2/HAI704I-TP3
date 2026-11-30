package fr.umontpellier.hai704i.agence.domain;

public record ResultatReservationAgence(ReservationAgence reservation, boolean dejaExistante, int statutHttp, String messageErreur){}
