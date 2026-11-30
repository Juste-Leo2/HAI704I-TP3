package fr.umontpellier.hai704i.comparateur.domain;

import java.time.LocalDate;

public interface AgenceClient
{
    ResultatComparaison chercherOffres(AgenceConfig agence, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes);
}
