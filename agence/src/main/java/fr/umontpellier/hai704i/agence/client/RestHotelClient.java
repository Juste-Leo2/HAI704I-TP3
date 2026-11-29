package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.domain.HotelClient;
import fr.umontpellier.hai704i.agence.domain.IncidentFournisseur;
import fr.umontpellier.hai704i.agence.domain.OffreAgence;
import fr.umontpellier.hai704i.agence.domain.ResultatRecherche;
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

    public RestHotelClient(
        RestClient.Builder builder,
        @Value("${agence.hotel.url}") String hotelUrl,
        @Value("${agence.hotel.connect-timeout-ms:2000}") int connectTimeoutMs,
        @Value("${agence.hotel.read-timeout-ms:3000}") int readTimeoutMs
    )
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.hotelUrl = hotelUrl;
        this.restClient = builder
            .baseUrl(hotelUrl)
            .requestFactory(factory)
            .build();
    }

    @Override
    public ResultatRecherche chercherOffres(
        String ville,
        LocalDate dateDebut,
        LocalDate dateFin,
        Integer nbPersonnes
    )
    {
        String uri = construireUri(ville, dateDebut, dateFin, nbPersonnes);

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

                    IncidentFournisseur incident = new IncidentFournisseur(
                        hotelUrl,
                        "ERREUR_SERVEUR",
                        "Reponse HTTP " + statut.value()
                    );
                    return new ResultatRecherche(List.of(), incident, null);
                });
        }
        catch (ResourceAccessException ex)
        {
            if (estTimeout(ex))
            {
                IncidentFournisseur incident = new IncidentFournisseur(
                    hotelUrl,
                    "TIMEOUT",
                    "Delai d'attente depasse"
                );
                return new ResultatRecherche(List.of(), incident, null);
            }

            IncidentFournisseur incident = new IncidentFournisseur(
                hotelUrl,
                "INJOIGNABLE",
                "Hotel injoignable"
            );
            return new ResultatRecherche(List.of(), incident, null);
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
