package cl.ufro.isoft.rickmorty.squanch;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import cl.ufro.isoft.rickmorty.service.EpisodeService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EpisodeController.class)
class EpisodeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private EpisodeService episodeService;

	@Test
	void getEpisodesBySeasonReturnsExpectedJsonFormat() throws Exception {
		when(episodeService.getEpisodesBySeason(1)).thenReturn(List.of(
				new SeasonEpisodeResponse("S01E01", "Pilot", "December 2, 2013", 19),
				new SeasonEpisodeResponse("S01E02", "Lawnmower Dog", "December 9, 2013", 19)
		));

		mockMvc.perform(get("/episodes/season/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].codigo").value("S01E01"))
				.andExpect(jsonPath("$[0].nombre").value("Pilot"))
				.andExpect(jsonPath("$[0].fecha_emision").value("December 2, 2013"))
				.andExpect(jsonPath("$[0].total_personajes").value(19))
				.andExpect(jsonPath("$[1].codigo").value("S01E02"));
	}

	@Test
	void getEpisodesBySeasonReturnsNotFoundForInvalidSeason() throws Exception {
		when(episodeService.getEpisodesBySeason(9))
				.thenThrow(new ResourceNotFoundException(
						"Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"));

		mockMvc.perform(get("/episodes/season/9"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error")
						.value("Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"));
	}
}
