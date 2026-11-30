package fr.umontpellier.hai704i.agence.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateReservationAgenceRequest(
    @NotBlank(message = "L'identifiant de l'offre est obligatoire.")
    String offreId,
    @NotBlank(message = "Le nom du client est obligatoire.")
    String nomClient,
    @NotBlank(message = "Le prenom du client est obligatoire.")
    String prenomClient,
    @NotBlank(message = "L'email du client est obligatoire.")
    @Email(message = "L'email du client est invalide.")
    String emailClient
){}
