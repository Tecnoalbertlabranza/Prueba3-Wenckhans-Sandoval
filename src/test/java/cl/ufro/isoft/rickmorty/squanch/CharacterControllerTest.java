package cl.ufro.isoft.rickmorty.squanch;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.dto.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse.FrequentCharacterDto;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import cl.ufro.isoft.rickmorty.service.CharacterService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CharacterController.class)
class CharacterControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CharacterService characterService;

	@Test
	void getLostCharactersReturnsExpectedJsonFormat() throws Exception {
		when(characterService.getLostCharacters()).thenReturn(List.of(
				new LostCharacterResponse(13, "Alien Googah", "unknown", "Earth (Replacement Dimension)", 1),
				new LostCharacterResponse(23, "Arcade Alien", "Male", "Immortality Field Resort", 5)
		));

		mockMvc.perform(get("/characters/lost"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].id").value(13))
				.andExpect(jsonPath("$[0].nombre").value("Alien Googah"))
				.andExpect(jsonPath("$[0].genero").value("unknown"))
				.andExpect(jsonPath("$[0].ubicacion_actual").value("Earth (Replacement Dimension)"))
				.andExpect(jsonPath("$[0].episodios").value(1))
				.andExpect(jsonPath("$[1].id").value(23))
				.andExpect(jsonPath("$[1].episodios").value(5));
	}

	@Test
	void getSpeciesDominanceReturnsExpectedJsonFormat() throws Exception {
		when(characterService.getSpeciesDominance("Human")).thenReturn(
				new SpeciesDominanceResponse(
						"Human",
						366,
						new FrequentCharacterDto(1, "Rick Sanchez", 51)
				)
		);

		mockMvc.perform(get("/characters/species-dominance/Human"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.especie").value("Human"))
				.andExpect(jsonPath("$.total_personajes").value(366))
				.andExpect(jsonPath("$.personaje_mas_frecuente.id").value(1))
				.andExpect(jsonPath("$.personaje_mas_frecuente.nombre").value("Rick Sanchez"))
				.andExpect(jsonPath("$.personaje_mas_frecuente.episodios").value(51));
	}

	@Test
	void getSpeciesDominanceReturnsNotFoundWhenSpeciesDoesNotExist() throws Exception {
		when(characterService.getSpeciesDominance("Inexistente"))
				.thenThrow(new ResourceNotFoundException("Especie 'Inexistente' no encontrada"));

		mockMvc.perform(get("/characters/species-dominance/Inexistente"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Especie 'Inexistente' no encontrada"));
	}
}
