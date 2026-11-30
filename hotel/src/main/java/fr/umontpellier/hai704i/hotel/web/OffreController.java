package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.Offre;
import fr.umontpellier.hai704i.hotel.domain.OffreIntrouvableException;
import fr.umontpellier.hai704i.hotel.domain.OffreService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/offres")
public class OffreController
{
    private final OffreService service;
    private final long delaiSimuleMs;
    private final boolean erreur500Simulee;

    public OffreController(OffreService service, @Value("${hotel.simul.delai-ms:0}") long delaiSimuleMs, @Value("${hotel.simul.erreur-500:false}") boolean erreur500Simulee)
    {
        this.service = service;
        this.delaiSimuleMs = delaiSimuleMs;
        this.erreur500Simulee = erreur500Simulee;
    }

    @GetMapping
    public OffresResponseDto lister(@RequestParam(required = false) String ville, @RequestParam(required = false) LocalDate dateDebut, @RequestParam(required = false) LocalDate dateFin, @RequestParam(required = false) Integer nbPersonnes) throws InterruptedException
    {
        if (erreur500Simulee)
        {
            throw new IllegalStateException("Erreur serveur simulee (500).");
        }
        if (delaiSimuleMs > 0)
        {
            Thread.sleep(delaiSimuleMs);
        }

        List<Offre> offres = service.chercher(ville, dateDebut, dateFin, nbPersonnes);
        List<OffreDto> dtos = new ArrayList<>();

        for (int i = 0; i < offres.size(); i++)
        {
            dtos.add(OffreDto.from(offres.get(i)));
        }

        return new OffresResponseDto(dtos);
    }

    @GetMapping("/{id}")
    public OffreDto trouver(@PathVariable String id)
    {
        Offre offre = service.trouverParId(id);
        if (offre == null)
        {
            throw new OffreIntrouvableException("L'offre " + id + " n'existe pas.");
        }
        return OffreDto.from(offre);
    }

    @GetMapping(value = "/{id}/photo", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> photo(@PathVariable String id) throws IOException
    {
        Offre offre = service.trouverParId(id);
        if (offre == null)
        {
            throw new OffreIntrouvableException("L'offre " + id + " n'existe pas.");
        }

        ClassPathResource fichier = new ClassPathResource("images/" + offre.photoNom());
        if (!fichier.exists())
        {
            throw new OffreIntrouvableException("La photo de l'offre " + id + " est introuvable.");
        }

        byte[] bytes = fichier.getInputStream().readAllBytes();
        String etag = "\"" + offre.id() + "-" + bytes.length + "\"";

        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .contentLength(bytes.length)
            .eTag(etag)
            .body(bytes);
    }
}
