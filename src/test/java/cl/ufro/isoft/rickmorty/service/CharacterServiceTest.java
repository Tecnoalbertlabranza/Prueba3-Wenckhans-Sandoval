package cl.ufro.isoft.rickmorty.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.CharacterApiDto;
import cl.ufro.isoft.rickmorty.client.dto.LocationRef;
import cl.ufro.isoft.rickmorty.dto.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse.FrequentCharacterDto;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CharacterServiceTest {

	private RickMortyApiClient apiClient;
	private CharacterService characterService;

	@BeforeEach
	void setUp() {
		apiClient = mock(RickMortyApiClient.class);
		characterService = new CharacterService(apiClient);
	}

	@Test
	void getLostCharactersFiltersUnknownStatusAndAlienSpecies() {
		CharacterApiDto lostAlien = new CharacterApiDto(
				13, "Alien Googah", "unknown", "Alien", "", "unknown",
				new LocationRef("unknown", ""),
				new LocationRef("Earth (Replacement Dimension)", "https://rickandmortyapi.com/api/location/20"),
				"", List.of("https://rickandmortyapi.com/api/episode/31"), "", "");

		CharacterApiDto aliveAlien = new CharacterApiDto(
				16, "Amish Cyborg", "Dead", "Alien", "", "Male",
				new LocationRef("unknown", ""),
				new LocationRef("Earth (Replacement Dimension)", ""),
				"", List.of("ep1"), "", "");

		CharacterApiDto unknownHuman = new CharacterApiDto(
				19, "Antenna Morty", "Alive", "Human", "", "Male",
				new LocationRef("unknown", ""),
				new LocationRef("Citadel of Ricks", ""),
				"", List.of("ep1", "ep2"), "", "");

		when(apiClient.getCharactersByIds(anyList()))
				.thenReturn(List.of(lostAlien, aliveAlien, unknownHuman));

		List<LostCharacterResponse> result = characterService.getLostCharacters();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<Integer>> idsCaptor = ArgumentCaptor.forClass(List.class);
		verify(apiClient).getCharactersByIds(idsCaptor.capture());
		assertThat(idsCaptor.getValue()).hasSize(100);
		assertThat(idsCaptor.getValue().getFirst()).isEqualTo(1);
		assertThat(idsCaptor.getValue().getLast()).isEqualTo(100);

		assertThat(result).containsExactly(new LostCharacterResponse(
				13,
				"Alien Googah",
				"unknown",
				"Earth (Replacement Dimension)",
				1
		));
	}

	@Test
	void getSpeciesDominanceReturnsTotalAndMostFrequentCharacter() {
		CharacterApiDto morty = new CharacterApiDto(
				2, "Morty Smith", "Alive", "Human", "", "Male",
				null, null, "", List.of("ep1", "ep2"), "", "");
		CharacterApiDto rick = new CharacterApiDto(
				1, "Rick Sanchez", "Alive", "Human", "", "Male",
				null, null, "", List.of("ep1", "ep2", "ep3"), "", "");

		when(apiClient.getCharactersBySpecies("Human")).thenReturn(List.of(morty, rick));

		SpeciesDominanceResponse result = characterService.getSpeciesDominance("Human");

		verify(apiClient).getCharactersBySpecies("Human");
		assertThat(result).isEqualTo(new SpeciesDominanceResponse(
				"Human",
				2,
				new FrequentCharacterDto(1, "Rick Sanchez", 3)
		));
	}

	@Test
	void getSpeciesDominanceBreaksTieByLowestId() {
		CharacterApiDto higherId = new CharacterApiDto(
				99, "Robot B", "Alive", "Robot", "", "unknown",
				null, null, "", List.of("ep1", "ep2"), "", "");
		CharacterApiDto lowerId = new CharacterApiDto(
				12, "Robot A", "Alive", "Robot", "", "unknown",
				null, null, "", List.of("ep1", "ep2"), "", "");

		when(apiClient.getCharactersBySpecies("Robot")).thenReturn(List.of(higherId, lowerId));

		SpeciesDominanceResponse result = characterService.getSpeciesDominance("Robot");

		assertThat(result.personajeMasFrecuente()).isEqualTo(new FrequentCharacterDto(12, "Robot A", 2));
	}

	@Test
	void getSpeciesDominanceThrowsNotFoundWhenNoCharactersExist() {
		when(apiClient.getCharactersBySpecies("UnknownSpecies")).thenReturn(List.of());

		assertThatThrownBy(() -> characterService.getSpeciesDominance("UnknownSpecies"))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessage("Especie 'UnknownSpecies' no encontrada");
	}
}
