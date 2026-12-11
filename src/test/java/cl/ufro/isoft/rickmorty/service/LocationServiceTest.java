package cl.ufro.isoft.rickmorty.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.CharacterApiDto;
import cl.ufro.isoft.rickmorty.client.dto.LocationApiDto;
import cl.ufro.isoft.rickmorty.client.dto.LocationRef;
import cl.ufro.isoft.rickmorty.dto.LocationCensusResponse;
import cl.ufro.isoft.rickmorty.dto.ResidentStatusCount;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocationServiceTest {

	private RickMortyApiClient apiClient;
	private LocationService locationService;

	@BeforeEach
	void setUp() {
		apiClient = mock(RickMortyApiClient.class);
		locationService = new LocationService(apiClient);
	}

	@Test
	void getLocationCensusCountsResidentStatusesCorrectly() {
		LocationApiDto location = new LocationApiDto(
				35,
				"Planet Squanch",
				"Planet",
				"Replacement Dimension",
				List.of(
						"https://rickandmortyapi.com/api/character/1",
						"https://rickandmortyapi.com/api/character/2",
						"https://rickandmortyapi.com/api/character/3",
						"https://rickandmortyapi.com/api/character/4"
				),
				"",
				""
		);

		List<CharacterApiDto> residents = List.of(
				characterWithStatus(1, "Alive"),
				characterWithStatus(2, "Alive"),
				characterWithStatus(3, "Dead"),
				characterWithStatus(4, "unknown")
		);

		when(apiClient.getLocationById(35)).thenReturn(location);
		when(apiClient.getCharactersByIds(List.of(1, 2, 3, 4))).thenReturn(residents);

		LocationCensusResponse response = locationService.getLocationCensus(35);

		verify(apiClient).getCharactersByIds(List.of(1, 2, 3, 4));
		assertThat(response).isEqualTo(new LocationCensusResponse(
				35,
				"Planet Squanch",
				"Planet",
				"Replacement Dimension",
				4,
				new ResidentStatusCount(2, 1, 1)
		));
	}

	@Test
	void getLocationCensusPropagatesNotFoundException() {
		when(apiClient.getLocationById(999))
				.thenThrow(new ResourceNotFoundException("Ubicación '999' no encontrada"));

		assertThatThrownBy(() -> locationService.getLocationCensus(999))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Ubicación '999' no encontrada");
	}

	private CharacterApiDto characterWithStatus(int id, String status) {
		return new CharacterApiDto(
				id, "Char " + id, status, "Alien", "", "unknown",
				new LocationRef("unknown", ""), new LocationRef("Planet Squanch", ""),
				"", List.of(), "", ""
		);
	}
}
