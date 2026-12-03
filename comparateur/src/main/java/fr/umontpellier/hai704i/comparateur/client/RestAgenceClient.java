package fr.umontpellier.hai704i.comparateur.client;

import fr.umontpellier.hai704i.comparateur.domain.AgenceClient;
import fr.umontpellier.hai704i.comparateur.domain.AgenceConfig;
import fr.umontpellier.hai704i.comparateur.domain.IncidentAgence;
import fr.umontpellier.hai704i.comparateur.domain.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domain.ReservationComparateur;
import fr.umontpellier.hai704i.comparateur.domain.ResultatComparaison;
import fr.umontpellier.hai704i.comparateur.domain.ResultatReservationComparateur;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class RestAgenceClient implements AgenceClient
{
    private final RestClient restClient;

    public RestAgenceClient(RestClient.Builder builder, @Value("${comparateur.connect-timeout-ms:2000}") int connectTimeoutMs, @Value("${comparateur.read-timeout-ms:5000}") int readTimeoutMs)
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = builder.requestFactory(factory).build();
    }

    @Override
    public ResultatComparaison chercherOffres(AgenceConfig agence, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        String uri = construireUri(agence.url(), ville, dateDebut, dateFin, nbPersonnes);

        try
        {
            return restClient.get()
                .uri(uri)
                .exchange((request, response) ->
                {
                    HttpStatusCode statut = response.getStatusCode();
                    if (statut.is2xxSuccessful())
                    {
                        OffresAgenceDto body = response.bodyTo(OffresAgenceDto.class);
                        return convertir(agence.nom(), body);
                    }
                    return new ResultatComparaison(List.of(), List.of(new IncidentAgence(agence.nom(), "Reponse HTTP " + statut.value())));
                });
        }
        catch (ResourceAccessException ex)
        {
            String cause = estTimeout(ex) ? "Delai d'attente depasse" : "Agence injoignable";
            return new ResultatComparaison(List.of(), List.of(new IncidentAgence(agence.nom(), cause)));
        }
    }

    @Override
    public ResultatReservationComparateur reserver(AgenceConfig agence, String offreId, String nomClient, String prenomClient, String emailClient, String idempotencyKey)
    {
        ReservationAgenceRequestDto body = new ReservationAgenceRequestDto(offreId, nomClient, prenomClient, emailClient);

        try
        {
            return restClient.post()
                .uri(agence.url() + "/api/v1/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", idempotencyKey)
                .body(body)
                .exchange((request, response) ->
                {
                    HttpStatusCode statut = response.getStatusCode();
                    if (statut.is2xxSuccessful())
                    {
                        ReservationAgenceResponseDto r = response.bodyTo(ReservationAgenceResponseDto.class);
                        ReservationComparateur res = new ReservationComparateur(r.id(), r.offreId(), r.nomClient(), r.prenomClient(), r.emailClient(), r.prixTotal(), r.statut());
                        return new ResultatReservationComparateur(true, res, null);
                    }
                    return new ResultatReservationComparateur(false, null, "Refus de l'agence (HTTP " + statut.value() + ")");
                });
        }
        catch (ResourceAccessException ex)
        {
            String cause = estTimeout(ex) ? "Delai d'attente depasse" : "Agence injoignable";
            return new ResultatReservationComparateur(false, null, cause);
        }
    }

    @Override
    public ResultatReservationComparateur trouverReservation(AgenceConfig agence, String reservationId)
    {
        try
        {
            return restClient.get()
                .uri(agence.url() + "/api/v1/reservations/" + reservationId)
                .exchange((request, response) ->
                {
                    HttpStatusCode statut = response.getStatusCode();
                    if (statut.is2xxSuccessful())
                    {
                        ReservationAgenceResponseDto r = response.bodyTo(ReservationAgenceResponseDto.class);
                        ReservationComparateur res = new ReservationComparateur(r.id(), r.offreId(), r.nomClient(), r.prenomClient(), r.emailClient(), r.prixTotal(), r.statut());
                        return new ResultatReservationComparateur(true, res, null);
                    }
                    return new ResultatReservationComparateur(false, null, "Reservation introuvable");
                });
        }
        catch (ResourceAccessException ex)
        {
            String cause = estTimeout(ex) ? "Delai d'attente depasse" : "Agence injoignable";
            return new ResultatReservationComparateur(false, null, cause);
        }
    }

    private String construireUri(String baseUrl, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + "/api/v1/offres");
        if (ville != null && !ville.isBlank())
        {
            builder.queryParam("ville", ville);
        }
        if (dateDebut != null)
        {
            builder.queryParam("dateDebut", dateDebut);
        }
        if (dateFin != null)
        {
            builder.queryParam("dateFin", dateFin);
        }
        if (nbPersonnes != null)
        {
            builder.queryParam("nbPersonnes", nbPersonnes);
        }
        return builder.toUriString();
    }

    private ResultatComparaison convertir(String nomAgence, OffresAgenceDto body)
    {
        List<OffreComparee> offres = new ArrayList<>();
        List<IncidentAgence> incidents = new ArrayList<>();

        if (body != null && body.offres() != null)
        {
            for (int i = 0; i < body.offres().size(); i++)
            {
                OffresAgenceDto.OffreDto o = body.offres().get(i);
                offres.add(new OffreComparee(o.id(), o.nomAgence(), o.nomHotel(), o.ville(), o.dateDebut(), o.dateFin(), o.nbPersonnes(), o.prix()));
            }
        }

        if (body != null && body.incidents() != null)
        {
            for (int i = 0; i < body.incidents().size(); i++)
            {
                OffresAgenceDto.IncidentDto inc = body.incidents().get(i);
                incidents.add(new IncidentAgence(nomAgence + " -> " + inc.fournisseur(), inc.cause()));
            }
        }

        return new ResultatComparaison(offres, incidents);
    }

    private boolean estTimeout(Throwable ex)
    {
        Throwable cause = ex;
        while (cause != null)
        {
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException)
            {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
