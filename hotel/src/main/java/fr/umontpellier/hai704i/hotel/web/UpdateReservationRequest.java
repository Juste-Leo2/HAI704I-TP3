package fr.umontpellier.hai704i.hotel.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateReservationRequest(
    @NotBlank(message = "Le nom du client est obligatoire.")
    String nomClient,
    @NotBlank(message = "Le prenom du client est obligatoire.")
    String prenomClient,
    @NotBlank(message = "L'email du client est obligatoire.")
    @Email(message = "L'email du client est invalide.")
    String emailClient
){}
