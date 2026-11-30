package fr.umontpellier.hai704i.hotel.domain;

public class ReservationIntrouvableException extends RuntimeException
{
    public ReservationIntrouvableException(String message)
    {
        super(message);
    }
}
