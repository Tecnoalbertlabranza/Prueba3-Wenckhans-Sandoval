package cl.ufro.isoft.rickmorty.squanch;

import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeResponse;
import cl.ufro.isoft.rickmorty.service.EpisodeService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// portal gun calibrated
@RestController
@RequestMapping("/episodes")
public class EpisodeController {

	private final EpisodeService episodeService;

	public EpisodeController(EpisodeService episodeService) {
		this.episodeService = episodeService;
	}

	@GetMapping("/season/{season}")
	public List<SeasonEpisodeResponse> getEpisodesBySeason(@PathVariable int season) {
		return episodeService.getEpisodesBySeason(season);
	}
}
