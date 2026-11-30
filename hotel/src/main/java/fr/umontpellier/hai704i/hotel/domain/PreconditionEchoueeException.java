package fr.umontpellier.hai704i.hotel.domain;

public class PreconditionEchoueeException extends RuntimeException
{
    public PreconditionEchoueeException(String message)
    {
        super(message);
    }
}
