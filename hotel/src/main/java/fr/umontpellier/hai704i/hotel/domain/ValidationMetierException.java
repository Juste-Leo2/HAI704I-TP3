package fr.umontpellier.hai704i.hotel.domain;

public class ValidationMetierException extends RuntimeException
{
    public ValidationMetierException(String message)
    {
        super(message);
    }
}

