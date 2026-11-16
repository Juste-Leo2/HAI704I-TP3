package fr.umontpellier.hai704i.hotel.domain;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OffreService
{
    private final OffreRepository repository;

    public OffreService(OffreRepository repository)
    {
        this.repository = repository;
    }

    public List<Offre> chercher(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        return repository.findAll(ville, dateDebut, dateFin, nbPersonnes);
    }

    public Offre trouverParId(String id)
    {
        return repository.findById(id);
    }
}
