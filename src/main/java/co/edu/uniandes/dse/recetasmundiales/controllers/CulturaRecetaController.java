package co.edu.uniandes.dse.recetasmundiales.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.CulturaRecetaService;

@RestController 
@RequestMapping("/culturas")
public class CulturaRecetaController {

    @Autowired 
    private CulturaRecetaService culturaRecetaService; 
    
    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Retrieves all recipes associated with the culture identified by the received ID in the URL.
	 *
	 * @param culturaId The ID of the culture for which recipes are being retrieved.
	 * @return List<RecetaDTO> - The recipes associated with the culture. If none are found, returns an empty list.
	 * @throws EntityNotFoundException If the culture with the provided ID is not found.
	 */
	@GetMapping(value = "/{culturaId}/culturas")
	@ResponseStatus(code = HttpStatus.OK)
	public List<RecetaDetailDTO> getRecetas(@PathVariable("culturaId") Long culturaId) throws EntityNotFoundException {
		List<RecetaEntity> recetaEntity = culturaRecetaService.getRecetas(culturaId);
		return modelMapper.map(recetaEntity, new TypeToken<List<RecetaDetailDTO>>() {
		}.getType());
	}


    /**
	 * Retrieves the recipe identified by the received ID in the URL, which is associated with the culture identified by the received ID in the URL.
	 *
	 * @param culturaId The ID of the culture for which the recipe is being retrieved.
	 * @param recetaId The ID of the recipe being retrieved from the culture.
	 * @return RecetaDTO - The recipe found within the culture.
	 * @throws EntityNotFoundException If the culture or recipe with the provided IDs are not found.
	 * @throws IllegalOperationException If the operation is not permitted.
	 */
	@GetMapping(value = "/{culturaId}/culturas/{recetaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public RecetaDetailDTO getReceta(@PathVariable("culturaId") Long culturaId, @PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException, IllegalOperationException {
		RecetaEntity recetaEntity = culturaRecetaService.getReceta(recetaId, culturaId);
		return modelMapper.map(recetaEntity, RecetaDetailDTO.class);
	}
}
