package cl.ufro.isoft.rickmorty.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.EpisodeApiDto;
import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EpisodeServiceTest {

	private RickMortyApiClient apiClient;
	private EpisodeService episodeService;

	@BeforeEach
	void setUp() {
		apiClient = mock(RickMortyApiClient.class);
		episodeService = new EpisodeService(apiClient);
	}

	@Test
	void getEpisodesBySeasonMapsEpisodesToExpectedDto() {
		EpisodeApiDto pilot = new EpisodeApiDto(
				1, "Pilot", "December 2, 2013", "S01E01",
				List.of("c1", "c2"), "", "");
		EpisodeApiDto lawnmower = new EpisodeApiDto(
				2, "Lawnmower Dog", "December 9, 2013", "S01E02",
				List.of("c1", "c2", "c3"), "", "");

		when(apiClient.getEpisodesBySeason(1)).thenReturn(List.of(pilot, lawnmower));

		List<SeasonEpisodeResponse> result = episodeService.getEpisodesBySeason(1);

		verify(apiClient).getEpisodesBySeason(1);
		assertThat(result).containsExactly(
				new SeasonEpisodeResponse("S01E01", "Pilot", "December 2, 2013", 2),
				new SeasonEpisodeResponse("S01E02", "Lawnmower Dog", "December 9, 2013", 3)
		);
	}

	@Test
	void getEpisodesBySeasonThrowsNotFoundWhenSeasonOutOfRange() {
		assertThatThrownBy(() -> episodeService.getEpisodesBySeason(9))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");

		assertThatThrownBy(() -> episodeService.getEpisodesBySeason(0))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Temporada '0' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");

		verifyNoInteractions(apiClient);
	}

	@Test
	void getEpisodesBySeasonThrowsNotFoundWhenApiReturnsEmptyList() {
		when(apiClient.getEpisodesBySeason(5)).thenReturn(List.of());

		assertThatThrownBy(() -> episodeService.getEpisodesBySeason(5))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Temporada '5' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");
	}
}
