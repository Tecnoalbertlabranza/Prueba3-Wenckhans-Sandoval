package cl.ufro.isoft.rickmorty.squanch;

import cl.ufro.isoft.rickmorty.dto.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.service.CharacterService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// portal gun calibrated
@RestController
@RequestMapping("/characters")
public class CharacterController {

	private final CharacterService characterService;

	public CharacterController(CharacterService characterService) {
		this.characterService = characterService;
	}

	@GetMapping("/lost")
	public List<LostCharacterResponse> getLostCharacters() {
		return characterService.getLostCharacters();
	}

	@GetMapping("/species-dominance/{species}")
	public SpeciesDominanceResponse getSpeciesDominance(@PathVariable String species) {
		return characterService.getSpeciesDominance(species);
	}
}
