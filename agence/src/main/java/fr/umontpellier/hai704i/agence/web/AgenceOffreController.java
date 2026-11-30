package fr.umontpellier.hai704i.agence.web;

import fr.umontpellier.hai704i.agence.domain.AgenceService;
import fr.umontpellier.hai704i.agence.domain.IncidentFournisseur;
import fr.umontpellier.hai704i.agence.domain.OffreAgence;
import fr.umontpellier.hai704i.agence.domain.ResultatMultiHotels;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/offres")
public class AgenceOffreController
{
    private final AgenceService service;
    private final String nomAgence;

    public AgenceOffreController(AgenceService service, @Value("${agence.nom:Agence Soleil}") String nomAgence)
    {
        this.service = service;
        this.nomAgence = nomAgence;
    }

    @GetMapping
    public ResponseEntity<?> lister(@RequestParam(required = false) String ville, @RequestParam(required = false) LocalDate dateDebut, @RequestParam(required = false) LocalDate dateFin, @RequestParam(required = false) Integer nbPersonnes)
    {
        ResultatMultiHotels res = service.rechercherTous(ville, dateDebut, dateFin, nbPersonnes);

        if (res.offres().isEmpty() && res.refusMetier() != null && res.incidents().isEmpty())
        {
            ProblemDetail pb = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), res.refusMetier());
            return ResponseEntity.status(422).body(pb);
        }

        if (res.offres().isEmpty() && res.nbHotelsInterroges() > 0 && res.incidents().size() == res.nbHotelsInterroges())
        {
            boolean tousTimeout = true;
            for (int i = 0; i < res.incidents().size(); i++)
            {
                if (!"TIMEOUT".equals(res.incidents().get(i).type()))
                {
                    tousTimeout = false;
                    break;
                }
            }

            HttpStatus statut = tousTimeout ? HttpStatus.GATEWAY_TIMEOUT : HttpStatus.BAD_GATEWAY;
            ProblemDetail pb = ProblemDetail.forStatusAndDetail(statut, "Aucun hotel n'a pu repondre.");
            return ResponseEntity.status(statut).body(pb);
        }

        List<OffresAgenceResponseDto.OffreAgenceDto> offresDto = new ArrayList<>();
        for (int i = 0; i < res.offres().size(); i++)
        {
            OffreAgence o = res.offres().get(i);
            offresDto.add(new OffresAgenceResponseDto.OffreAgenceDto(o.id(), nomAgence, o.nomHotel(), o.ville(), o.dateDebut(), o.dateFin(), o.nbPersonnes(), o.prix()));
        }

        List<OffresAgenceResponseDto.IncidentDto> incidentsDto = new ArrayList<>();
        for (int i = 0; i < res.incidents().size(); i++)
        {
            IncidentFournisseur inc = res.incidents().get(i);
            incidentsDto.add(new OffresAgenceResponseDto.IncidentDto(inc.fournisseur(), inc.cause()));
        }

        return ResponseEntity.ok(new OffresAgenceResponseDto(offresDto, incidentsDto));
    }
}
