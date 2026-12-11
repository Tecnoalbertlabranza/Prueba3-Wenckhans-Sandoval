package cl.ufro.isoft.rickmorty.squanch;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.dto.LostCharacterResponse;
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
}
