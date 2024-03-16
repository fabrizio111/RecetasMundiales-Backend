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

	/**
	 * Asocia un pais existente con una cultura existente
	 *
	 * @param paisId El ID del pais que se va a asociar
	 * @param culturaId   El ID de la cultura a la cual se le va a asociar el pais
	 * @return JSON {@link PaisDetailDTO} - El pais asociado.
	 */
	@PostMapping(value = "/{culturaId}/paises/{paisId}")
	@ResponseStatus(code = HttpStatus.OK)
	public PaisDetailDTO addPais(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException {
		PaisEntity paisEntity = culturaPaisService.addPais(culturaId, paisId);
		return modelMapper.map(paisEntity, PaisDetailDTO.class);
	}

	/**
	 * Busca y devuelve el pais con el ID recibido en la URL, relativo a una cultura.
	 *
	 * @param paisId El ID del pais que se busca
	 * @param culturaId   El ID de la cultura de la cual se busca el pais
	 * @return {@link PaisDetailDTO} - El pais encontrado en la cultura.
	 */
	@GetMapping(value = "/{culturaId}/paises/{paisId}")
	@ResponseStatus(code = HttpStatus.OK)
	public PaisDetailDTO getPais(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException, IllegalOperationException {
		PaisEntity paisEntity = culturaPaisService.getPais(culturaId, paisId);
		return modelMapper.map(paisEntity, PaisDetailDTO.class);
	}

	/**
	 * Actualiza la lista de paises de una cultura con la lista que se recibe en el
	 * cuerpo.
	 *
	 * @param culturaId  El ID de la cultura a la cual se le va a asociar la lista de paises
	 * @param paises JSONArray {@link PaisDTO} - La lista de paises que se desea
	 *                guardar.
	 * @return JSONArray {@link PaisDetailDTO} - La lista actualizada.
	 */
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

	/**
	 * Busca y devuelve todos los paises que existen en una cultura.
	 *
	 * @param culturaId El ID de la cultura de la cual se buscan los paises
	 * @return JSONArray {@link PaisDetailDTO} - Los paises encontrados en la
	 *         cultura. Si no hay ninguno retorna una lista vacía.
	 */
	@GetMapping(value = "/{culturaId}/paises")
	@ResponseStatus(code = HttpStatus.OK)
	public List<PaisDetailDTO> getPaises(@PathVariable("culturaId") Long culturaId) throws EntityNotFoundException {
		List<PaisEntity> paisEntity = culturaPaisService.getPaises(culturaId);
		return modelMapper.map(paisEntity, new TypeToken<List<PaisDetailDTO>>() {
		}.getType());
	}

	/**
	 * Elimina la conexión entre el pais y la cultura recibidos en la URL.
	 *
	 * @param culturaId   El ID de la cultura a la cual se le va a desasociar el pais
	 * @param paisId El ID del pais que se desasocia
	 */
	@DeleteMapping(value = "/{culturaId}/paises/{paisId}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void removePais(@PathVariable("paisId") Long paisId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException {
		culturaPaisService.removePais(culturaId, paisId);
	}
}
