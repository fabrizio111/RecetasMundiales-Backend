package co.edu.uniandes.dse.RecetasMundiales.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.RecetasMundiales.dto.PaisDTO;
import co.edu.uniandes.dse.RecetasMundiales.dto.PaisDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.PaisEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.CulturaPaisService;

@RestController
@RequestMapping("/culturas")
public class CulturaPaisController {
    @Autowired
	private CulturaPaisService culturaPaisService;

	@Autowired
	private ModelMapper modelMapper;

	@PostMapping(value = "/{culturaId}/paises/{paisId}")
	@ResponseStatus(code = HttpStatus.OK)
	public PaisDetailDTO addPais(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException {
		PaisEntity paisEntity = culturaPaisService.addPais(culturaId, paisId);
		return modelMapper.map(paisEntity, PaisDetailDTO.class);
	}

	@GetMapping(value = "/{culturaId}/paises/{paisId}")
	@ResponseStatus(code = HttpStatus.OK)
	public PaisDetailDTO getPais(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException, IllegalOperationException {
		PaisEntity paisEntity = culturaPaisService.getPais(culturaId, paisId);
		return modelMapper.map(paisEntity, PaisDetailDTO.class);
	}

	@PutMapping(value = "/{culturaId}/paises")
	@ResponseStatus(code = HttpStatus.OK)
	public List<PaisDetailDTO> addPaises(@PathVariable("culturaId") Long culturaId, @RequestBody List<PaisDTO> paises)
			throws EntityNotFoundException {
		List<PaisEntity> entities = modelMapper.map(paises, new TypeToken<List<PaisEntity>>() {
		}.getType());
		List<PaisEntity> paisesList = culturaPaisService.replacePaises(culturaId, entities);
		return modelMapper.map(paisesList, new TypeToken<List<PaisDetailDTO>>() {
		}.getType());
	}

	@GetMapping(value = "/{culturaId}/paises")
	@ResponseStatus(code = HttpStatus.OK)
	public List<PaisDetailDTO> getPaises(@PathVariable("culturaId") Long culturaId) throws EntityNotFoundException {
		List<PaisEntity> paisEntity = culturaPaisService.getPaises(culturaId);
		return modelMapper.map(paisEntity, new TypeToken<List<PaisDetailDTO>>() {
		}.getType());
	}

	@DeleteMapping(value = "/{culturaId}/paises/{paisId}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void removePais(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException {
		culturaPaisService.removePais(culturaId, paisId);
	}
}
