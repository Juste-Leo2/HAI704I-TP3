package fr.umontpellier.hai704i.hotel;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReservationControllerTests
{
    @Autowired
    private MockMvc mockMvc;

    @Test
    void creerSansAuthentificationRetourne401() throws Exception
    {
        String body = """
            {
              "offreId": "1",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        mockMvc.perform(post("/api/v1/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string("WWW-Authenticate", "Agency"));
    }

    @Test
    void creerEtLireReservationRetourne201Et200() throws Exception
    {
        String body = """
            {
              "offreId": "1",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        MvcResult result = mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(header().string("ETag", "\"1\""))
            .andExpect(jsonPath("$.offreId").value("1"))
            .andExpect(jsonPath("$.nomClient").value("Dupont"))
            .andExpect(jsonPath("$.prixTotal").value(120.0))
            .andExpect(jsonPath("$.statut").value("CONFIRMEE"))
            .andReturn();

        String location = result.getResponse().getHeader("Location");

        mockMvc.perform(get(location)
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123"))
            .andExpect(status().isOk())
            .andExpect(header().string("ETag", "\"1\""))
            .andExpect(jsonPath("$.nomClient").value("Dupont"))
            .andExpect(jsonPath("$.statut").value("CONFIRMEE"));
    }

    @Test
    void creerSurOffreDejaReserveeRetourne409() throws Exception
    {
        String body = """
            {
              "offreId": "1",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict());
    }

    @Test
    void creerSurOffreInexistanteRetourne404() throws Exception
    {
        String body = """
            {
              "offreId": "999",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    @Test
    void rejeuAvecMemeCleIdempotenceRetourne200SansDoublon() throws Exception
    {
        String body = """
            {
              "offreId": "1",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        MvcResult premier = mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .header("Idempotency-Key", "cle-test-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("res-101"))
            .andReturn();

        mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .header("Idempotency-Key", "cle-test-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("res-101"))
            .andExpect(jsonPath("$.statut").value("CONFIRMEE"));
    }

    @Test
    void creerAvecDonneesInvalidesRetourne422() throws Exception
    {
        String body = """
            {
              "offreId": "1",
              "nomClient": "",
              "prenomClient": "Jean",
              "emailClient": "pas-un-email"
            }
            """;

        mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().is(422));
    }

    @Test
    void modifierAvecBonETagPuisETagPerimeRetourne200Puis412() throws Exception
    {
        String createBody = """
            {
              "offreId": "1",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        MvcResult created = mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andReturn();

        String location = created.getResponse().getHeader("Location");
        String updateBody = """
            {
              "nomClient": "Dupont",
              "prenomClient": "Marc",
              "emailClient": "marc.dupont@exemple.fr"
            }
            """;

        mockMvc.perform(put(location)
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .header("If-Match", "\"1\"")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
            .andExpect(status().isOk())
            .andExpect(header().string("ETag", "\"2\""))
            .andExpect(jsonPath("$.prenomClient").value("Marc"));

        mockMvc.perform(put(location)
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .header("If-Match", "\"1\"")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
            .andExpect(status().isPreconditionFailed());
    }

    @Test
    void annulerEstIdempotentEtLibereOffre() throws Exception
    {
        String createBody = """
            {
              "offreId": "1",
              "nomClient": "Dupont",
              "prenomClient": "Jean",
              "emailClient": "jean.dupont@exemple.fr"
            }
            """;

        MvcResult created = mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andReturn();

        String location = created.getResponse().getHeader("Location");

        mockMvc.perform(delete(location)
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123"))
            .andExpect(status().isNoContent());

        mockMvc.perform(delete(location)
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123"))
            .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/reservations")
                .header("X-Agency-Id", "agence1")
                .header("X-Agency-Secret", "secret123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated());
    }
}
