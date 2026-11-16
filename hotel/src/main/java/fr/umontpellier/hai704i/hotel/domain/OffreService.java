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
        if (nbPersonnes != null && nbPersonnes <= 0)
        {
            throw new ValidationMetierException("Le nombre de personnes doit etre superieur a 0.");
        }
        if (dateDebut != null && dateFin != null && dateDebut.isAfter(dateFin))
        {
            throw new ValidationMetierException("La date de debut doit etre avant la date de fin.");
        }
        return repository.findAll(ville, dateDebut, dateFin, nbPersonnes);
    }

    public Offre trouverParId(String id)
    {
        return repository.findById(id);
    }
}
