package fr.umontpellier.hai704i.hotel.persistence;

import fr.umontpellier.hai704i.hotel.domain.Offre;
import fr.umontpellier.hai704i.hotel.domain.OffreRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hotel.persistence", havingValue = "memory")
public class InMemoryOffreRepository implements OffreRepository
{
    private final List<Offre> offres;

    public InMemoryOffreRepository(
        @Value("${hotel.nom:Hotel du Parc}") String nomHotel,
        @Value("${hotel.ville:Montpellier}") String ville
    )
    {
        this.offres = new ArrayList<>();
        this.offres.add(new Offre("1", nomHotel, ville, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), 2, 120.0, "chambre1.png"));
        this.offres.add(new Offre("2", nomHotel, ville, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10), 4, 210.0, "chambre2.png"));
        this.offres.add(new Offre("3", nomHotel, "Paris", LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 8), 1, 95.0, "chambre3.png"));
    }

    @Override
    public List<Offre> findAll(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        List<Offre> resultat = new ArrayList<>();

        for (int i = 0; i < offres.size(); i++)
        {
            Offre o = offres.get(i);

            if (ville != null && !o.ville().equalsIgnoreCase(ville))
            {
                continue;
            }
            if (dateDebut != null && o.dateDebut().isAfter(dateDebut))
            {
                continue;
            }
            if (dateFin != null && o.dateFin().isBefore(dateFin))
            {
                continue;
            }
            if (nbPersonnes != null && o.nbPersonnes() < nbPersonnes)
            {
                continue;
            }

            resultat.add(o);
        }

        return resultat;
    }

    @Override
    public Offre findById(String id)
    {
        for (int i = 0; i < offres.size(); i++)
        {
            Offre o = offres.get(i);
            if (o.id().equals(id))
            {
                return o;
            }
        }
        return null;
    }
}
