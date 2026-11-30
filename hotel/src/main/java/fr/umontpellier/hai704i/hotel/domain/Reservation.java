package fr.umontpellier.hai704i.hotel.domain;

public class Reservation
{
    private final String id;
    private final String offreId;
    private String nomClient;
    private String prenomClient;
    private String emailClient;
    private final double prixTotal;
    private String statut;
    private int version;

    public Reservation(String id, String offreId, String nomClient, String prenomClient, String emailClient, double prixTotal)
    {
        this.id = id;
        this.offreId = offreId;
        this.nomClient = nomClient;
        this.prenomClient = prenomClient;
        this.emailClient = emailClient;
        this.prixTotal = prixTotal;
        this.statut = "CONFIRMEE";
        this.version = 1;
    }

    public String getId()
    {
        return id;
    }

    public String getOffreId()
    {
        return offreId;
    }

    public String getNomClient()
    {
        return nomClient;
    }

    public void setNomClient(String nomClient)
    {
        this.nomClient = nomClient;
    }

    public String getPrenomClient()
    {
        return prenomClient;
    }

    public void setPrenomClient(String prenomClient)
    {
        this.prenomClient = prenomClient;
    }

    public String getEmailClient()
    {
        return emailClient;
    }

    public void setEmailClient(String emailClient)
    {
        this.emailClient = emailClient;
    }

    public double getPrixTotal()
    {
        return prixTotal;
    }

    public String getStatut()
    {
        return statut;
    }

    public void setStatut(String statut)
    {
        this.statut = statut;
    }

    public int getVersion()
    {
        return version;
    }

    public void incrementerVersion()
    {
        this.version = this.version + 1;
    }
}
