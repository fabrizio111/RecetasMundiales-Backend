package co.edu.uniandes.dse.recetasmundiales.controllers;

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

import co.edu.uniandes.dse.recetasmundiales.dto.CulturaDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.CulturaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.RecetaCulturaService;

@RestController
@RequestMapping("/recetas")


public class RecetaCulturaController {

    @Autowired
    private RecetaCulturaService recetaCulturaService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Asocia una receta existente a una cultura existente 
	 *
	 * @param recetaId El id de la receta que se va a asociar a la cultura.
	 * @param culturaId El id del cultura a la que se va a asociar a la receta.
	 * @return JSON {@link RecetaDTO} - La receta asociada a la cultura.
	 */
    @PostMapping(value = "/{culturaId}/recetas/{recetaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public RecetaDTO addReceta(@PathVariable("culturaId") Long culturaId, @PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException {
		RecetaEntity recetaEntity = recetaCulturaService.addReceta(recetaId, culturaId);
		return modelMapper.map(recetaEntity, RecetaDTO.class);
	}

    /**
	 * Retrieves all the cultures associated with the recipe identified by the received ID in the URL.
	 *
	 * @param recetaId The ID of the recipe for which cultures are being retrieved.
	 * @return List<CulturaDTO> - The cultures associated with the recipe. If none are found, returns an empty list.
	 * @throws EntityNotFoundException If the recipe with the provided ID is not found.
	 */
	@GetMapping(value = "/{recetaId}/recetas")
	@ResponseStatus(code = HttpStatus.OK)
	public List<CulturaDetailDTO> getCulturas(@PathVariable("recetaId") Long recetaId) throws EntityNotFoundException {
		List<CulturaEntity> culturaEntity = recetaCulturaService.getCulturas(recetaId);
		return modelMapper.map(culturaEntity, new TypeToken<List<CulturaDetailDTO>>() {
		}.getType());
	}

    /**
	 * Retrieves the culture identified by the received ID in the URL, which is associated with the recipe identified by the received ID in the URL.
	 *
	 * @param recetaId The ID of the recipe for which the culture is being retrieved.
	 * @param culturaId The ID of the culture being retrieved from the recipe.
	 * @return CulturaDTO - The culture found within the recipe.
	 * @throws EntityNotFoundException If the culture or recipe with the provided IDs are not found.
	 * @throws IllegalOperationException If the operation is not permitted.
	 */
	@GetMapping(value = "/{recetaId}/recetas/{culturaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public CulturaDetailDTO getCultura(@PathVariable("recetaId") Long recetaId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity culturaEntity = recetaCulturaService.getCultura(culturaId, recetaId);
		return modelMapper.map(culturaEntity, CulturaDetailDTO.class);
	}

    /**
      * Updates the list of cultures for a recipe with the list received in the request body.
      *
      * @param recetaId The ID of the recipe whose list of cultures is to be updated.
      * @param culturas List<CulturaDTO> - The list of cultures to be saved.
      * @return List<CulturaDTO> - The updated list of cultures.
      * @throws EntityNotFoundException If the recipe with the provided ID is not found.
      */
	@PutMapping(value = "/{recetaId}/culturas")
	@ResponseStatus(code = HttpStatus.OK)
	public List<CulturaDTO> replaceCulturas(@PathVariable("recetaId") Long recetaId, @RequestBody List<CulturaDTO> culturas)
			throws EntityNotFoundException {
		List<CulturaEntity> entities = modelMapper.map(culturas, new TypeToken<List<CulturaEntity>>() {
		}.getType());
		List<CulturaEntity> culturaList = recetaCulturaService.replaceCulturas(recetaId, entities);
		return modelMapper.map(culturaList, new TypeToken<List<CulturaDTO>>() {
		}.getType());
	}

    /**
      * Removes the association between the recipe and the culture received in the URL.
      *
      * @param recetaId The ID of the recipe from which the culture is to be disassociated.
      * @param culturaId The ID of the culture to be disassociated from the recipe.
      * @throws EntityNotFoundException If either the recipe or the culture with the provided IDs is not found.
      */
	@DeleteMapping(value = "/{recetaId}/culturas/{culturaId}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void removeCultura(@PathVariable("recetaId") Long recetaId, @PathVariable("culturaId") Long culturaId)
			throws EntityNotFoundException {
		recetaCulturaService.removeCultura(recetaId, culturaId);
	}
}
