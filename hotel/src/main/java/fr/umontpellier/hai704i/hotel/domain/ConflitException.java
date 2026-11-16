package fr.umontpellier.hai704i.hotel.domain;

public class ConflitException extends RuntimeException
{
    public ConflitException(String message)
    {
        super(message);
    }
}

