package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.domain.HotelClient;
import fr.umontpellier.hai704i.agence.domain.IncidentFournisseur;
import fr.umontpellier.hai704i.agence.domain.OffreAgence;
import fr.umontpellier.hai704i.agence.domain.ReservationAgence;
import fr.umontpellier.hai704i.agence.domain.ResultatRecherche;
import fr.umontpellier.hai704i.agence.domain.ResultatReservationAgence;
import java.io.IOException;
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
public class RestHotelClient implements HotelClient
{
    private final RestClient restClient;
    private final String hotelUrl;
    private final String agencyId;
    private final String agencySecret;

    public RestHotelClient(
        RestClient.Builder builder,
        @Value("${agence.hotel.url}") String hotelUrl,
        @Value("${agence.hotel.connect-timeout-ms:2000}") int connectTimeoutMs,
        @Value("${agence.hotel.read-timeout-ms:3000}") int readTimeoutMs,
        @Value("${agence.auth.agency-id:agence1}") String agencyId,
        @Value("${agence.auth.agency-secret:secret123}") String agencySecret
    )
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.hotelUrl = hotelUrl;
        this.agencyId = agencyId;
        this.agencySecret = agencySecret;
        this.restClient = builder
            .baseUrl(hotelUrl)
            .requestFactory(factory)
            .build();
    }

    @Override
    public ResultatRecherche chercherOffres(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        return chercherOffres(hotelUrl, hotelUrl, ville, dateDebut, dateFin, nbPersonnes);
    }

    @Override
    public ResultatRecherche chercherOffres(String hotelId, String targetUrl, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        String uri = targetUrl + construireUri(ville, dateDebut, dateFin, nbPersonnes);

        try
        {
            return restClient.get()
                .uri(uri)
                .exchange((request, response) ->
                {
                    HttpStatusCode statut = response.getStatusCode();
                    MediaType contentType = response.getHeaders().getContentType();

                    if (statut.is2xxSuccessful())
                    {
                        OffresHotelResponseDto body = response.bodyTo(OffresHotelResponseDto.class);
                        List<OffreAgence> offres = convertirOffres(body);
                        return new ResultatRecherche(offres, null, null);
                    }

                    if (statut.is4xxClientError())
                    {
                        String message = lireMessageErreur(response, statut.value(), contentType);
                        return new ResultatRecherche(List.of(), null, message);
                    }

                    IncidentFournisseur incident = new IncidentFournisseur(hotelId, "ERREUR_SERVEUR", "Reponse HTTP " + statut.value());
                    return new ResultatRecherche(List.of(), incident, null);
                });
        }
        catch (ResourceAccessException ex)
        {
            if (estTimeout(ex))
            {
                IncidentFournisseur incident = new IncidentFournisseur(hotelId, "TIMEOUT", "Delai d'attente depasse");
                return new ResultatRecherche(List.of(), incident, null);
            }

            IncidentFournisseur incident = new IncidentFournisseur(hotelId, "INJOIGNABLE", "Hotel injoignable");
            return new ResultatRecherche(List.of(), incident, null);
        }
    }

    @Override
    public ResultatReservationAgence reserver(String targetUrl, String offreId, String nomClient, String prenomClient, String emailClient, String idempotencyKey)
    {
        ReservationHotelRequestDto body = new ReservationHotelRequestDto(offreId, nomClient, prenomClient, emailClient);

        try
        {
            RestClient.RequestBodySpec spec = restClient.post()
                .uri(targetUrl + "/api/v1/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Agency-Id", agencyId)
                .header("X-Agency-Secret", agencySecret);

            if (idempotencyKey != null && !idempotencyKey.isBlank())
            {
                spec = spec.header("Idempotency-Key", idempotencyKey);
            }

            return spec.body(body)
                .exchange((request, response) ->
                {
                    HttpStatusCode statut = response.getStatusCode();
                    MediaType contentType = response.getHeaders().getContentType();

                    if (statut.is2xxSuccessful())
                    {
                        ReservationHotelResponseDto res = response.bodyTo(ReservationHotelResponseDto.class);
                        ReservationAgence r = new ReservationAgence(res.id(), res.offreId(), res.nomClient(), res.prenomClient(), res.emailClient(), res.prixTotal(), res.statut());
                        boolean dejaExistante = statut.value() == 200;
                        return new ResultatReservationAgence(r, dejaExistante, statut.value(), null);
                    }

                    String message = lireMessageErreur(response, statut.value(), contentType);
                    return new ResultatReservationAgence(null, false, statut.value(), message);
                });
        }
        catch (ResourceAccessException ex)
        {
            if (estTimeout(ex))
            {
                return new ResultatReservationAgence(null, false, 504, "Delai d'attente depasse vers l'hotel");
            }
            return new ResultatReservationAgence(null, false, 502, "Hotel injoignable");
        }
    }

    @Override
    public ResultatReservationAgence trouverReservation(String targetUrl, String reservationId)
    {
        try
        {
            return restClient.get()
                .uri(targetUrl + "/api/v1/reservations/" + reservationId)
                .header("X-Agency-Id", agencyId)
                .header("X-Agency-Secret", agencySecret)
                .exchange((request, response) ->
                {
                    HttpStatusCode statut = response.getStatusCode();
                    MediaType contentType = response.getHeaders().getContentType();

                    if (statut.is2xxSuccessful())
                    {
                        ReservationHotelResponseDto res = response.bodyTo(ReservationHotelResponseDto.class);
                        ReservationAgence r = new ReservationAgence(res.id(), res.offreId(), res.nomClient(), res.prenomClient(), res.emailClient(), res.prixTotal(), res.statut());
                        return new ResultatReservationAgence(r, false, statut.value(), null);
                    }

                    String message = lireMessageErreur(response, statut.value(), contentType);
                    return new ResultatReservationAgence(null, false, statut.value(), message);
                });
        }
        catch (ResourceAccessException ex)
        {
            if (estTimeout(ex))
            {
                return new ResultatReservationAgence(null, false, 504, "Delai d'attente depasse vers l'hotel");
            }
            return new ResultatReservationAgence(null, false, 502, "Hotel injoignable");
        }
    }

    private String construireUri(
        String ville,
        LocalDate dateDebut,
        LocalDate dateFin,
        Integer nbPersonnes
    )
    {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/api/v1/offres");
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

    private List<OffreAgence> convertirOffres(OffresHotelResponseDto body)
    {
        List<OffreAgence> resultat = new ArrayList<>();
        if (body == null || body.offres() == null)
        {
            return resultat;
        }

        for (int i = 0; i < body.offres().size(); i++)
        {
            OffreHotelDto dto = body.offres().get(i);
            resultat.add(new OffreAgence(
                dto.id(),
                dto.nomHotel(),
                dto.ville(),
                dto.dateDebut(),
                dto.dateFin(),
                dto.nbPersonnes(),
                dto.prix(),
                dto.photoUrl()
            ));
        }
        return resultat;
    }

    private String lireMessageErreur(
        RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse response,
        int code,
        MediaType contentType
    ) throws IOException
    {
        if (contentType != null && contentType.getSubtype().contains("json"))
        {
            ProblemDetailDto pb = response.bodyTo(ProblemDetailDto.class);
            if (pb != null && pb.detail() != null)
            {
                return "Refus HTTP " + code + " : " + pb.detail();
            }
        }
        return "Refus HTTP " + code;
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
