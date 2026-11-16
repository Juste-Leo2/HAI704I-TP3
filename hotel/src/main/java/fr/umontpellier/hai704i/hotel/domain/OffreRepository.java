package fr.umontpellier.hai704i.hotel.domain;

import java.time.LocalDate;
import java.util.List;

public interface OffreRepository
{
    List<Offre> findAll(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes);
    Offre findById(String id);
}
