package fr.umontpellier.hai704i.hotel.persistence;

import fr.umontpellier.hai704i.hotel.domain.Reservation;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservations")
public class ReservationEntity
{
    @Id
    private String id;
    private String offreId;
    private String nomClient;
    private String prenomClient;
    private String emailClient;
    private double prixTotal;
    private String statut;
    private int version;

    protected ReservationEntity()
    {
    }

    public static ReservationEntity fromDomain(Reservation r)
    {
        ReservationEntity entity = new ReservationEntity();
        entity.id = r.getId();
        entity.offreId = r.getOffreId();
        entity.nomClient = r.getNomClient();
        entity.prenomClient = r.getPrenomClient();
        entity.emailClient = r.getEmailClient();
        entity.prixTotal = r.getPrixTotal();
        entity.statut = r.getStatut();
        entity.version = r.getVersion();
        return entity;
    }

    public Reservation toDomain()
    {
        Reservation r = new Reservation(id, offreId, nomClient, prenomClient, emailClient, prixTotal);
        r.setStatut(statut);
        for (int i = 1; i < version; i++)
        {
            r.incrementerVersion();
        }
        return r;
    }

    public String getId()
    {
        return id;
    }
}
