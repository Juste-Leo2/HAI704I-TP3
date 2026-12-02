package fr.umontpellier.hai704i.hotel.persistence;

import fr.umontpellier.hai704i.hotel.domain.Offre;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "offres")
public class OffreEntity
{
    @Id
    private String id;
    private String nomHotel;
    private String ville;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int nbPersonnes;
    private double prix;
    private String photoNom;

    protected OffreEntity()
    {
    }

    public OffreEntity(
        String id,
        String nomHotel,
        String ville,
        LocalDate dateDebut,
        LocalDate dateFin,
        int nbPersonnes,
        double prix,
        String photoNom
    )
    {
        this.id = id;
        this.nomHotel = nomHotel;
        this.ville = ville;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbPersonnes = nbPersonnes;
        this.prix = prix;
        this.photoNom = photoNom;
    }

    public Offre toDomain()
    {
        return new Offre(id, nomHotel, ville, dateDebut, dateFin, nbPersonnes, prix, photoNom);
    }

    public String getId()
    {
        return id;
    }

    public String getNomHotel()
    {
        return nomHotel;
    }

    public String getVille()
    {
        return ville;
    }

    public LocalDate getDateDebut()
    {
        return dateDebut;
    }

    public LocalDate getDateFin()
    {
        return dateFin;
    }

    public int getNbPersonnes()
    {
        return nbPersonnes;
    }

    public double getPrix()
    {
        return prix;
    }

    public String getPhotoNom()
    {
        return photoNom;
    }
}
