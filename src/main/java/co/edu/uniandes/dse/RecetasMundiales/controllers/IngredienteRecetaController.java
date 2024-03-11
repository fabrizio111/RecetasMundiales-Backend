package co.edu.uniandes.dse.RecetasMundiales.controllers;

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

import co.edu.uniandes.dse.RecetasMundiales.dto.RecetaDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.IngredienteRecetaService;

@RestController
@RequestMapping("/ingredientes")
public class IngredienteRecetaController {

    @Autowired
    private IngredienteRecetaService ingredienteRecetaService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Busca y devuelve la receta con el ID recibido en la URL, relativo a un ingrediente.
	 *
	 * @param ingredienteId El ID del ingrediente del cual se busca la receta
	 * @param recetaId   El ID de la receta que se busca
	 * @return {@link RecetaDetailDTO} - La receta encontrado en el ingrediente.
	 */
	@GetMapping(value = "/{ingredienteId}/recetas/{recetaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public RecetaDetailDTO getReceta(@PathVariable("ingredienteId") Long ingredienteId, @PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException, IllegalOperationException {
		RecetaEntity recetaEntity = ingredienteRecetaService.getReceta(ingredienteId, recetaId);
		return modelMapper.map(recetaEntity, RecetaDetailDTO.class);
	}

    /**
	 * Busca y devuelve todas las recetas que existen en un ingrediente.
	 *
	 * @param ingredientesId El ID del ingrediente del cual se buscan las recetas
	 * @return JSONArray {@link RecetaDetailDTO} - Las recetas encontrados en el ingrediente.
	 *         Si no hay ninguno retorna una lista vacía.
	 */
	@GetMapping(value = "/{ingredienteId}/recetas")
	@ResponseStatus(code = HttpStatus.OK)
	public List<RecetaDetailDTO> getRecetas(@PathVariable("ingredienteId") Long ingredienteId) throws EntityNotFoundException {
		List<RecetaEntity> recetaEntity = ingredienteRecetaService.getRecetas(ingredienteId);
		return modelMapper.map(recetaEntity, new TypeToken<List<RecetaDetailDTO>>() {
		}.getType());
	}

    
}
