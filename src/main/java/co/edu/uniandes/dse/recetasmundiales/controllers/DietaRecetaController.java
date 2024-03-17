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

import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.DietaRecetaService;

@RestController
@RequestMapping("/dietas")
public class DietaRecetaController {

    @Autowired
	private DietaRecetaService dietaRecetaService;

	@Autowired
	private ModelMapper modelMapper;

    /**
	 * Busca y devuelve todas las recetas asociadas a una dieta.
	 *
	 * @param dietaId El id de la dieta de la que se quieren las recetas.
	 * @return JSONArray {@link RecetaDetailDTO} - Las recetas asociadas a la dieta. Si no hay ninguna, retorna una lista vacía.
	 */
	@GetMapping(value = "/{dietaId}/recetas")
	@ResponseStatus(code = HttpStatus.OK)
	public List<RecetaDetailDTO> getRecetas(@PathVariable("dietaId") Long dietaId) throws EntityNotFoundException {
		List<RecetaEntity> recetaEntity = dietaRecetaService.getRecetas(dietaId);
		return modelMapper.map(recetaEntity, new TypeToken<List<RecetaDetailDTO>>() {
		}.getType());
	}

    /**
	 * Busca y devuelve la receta con el id recibido en el URL, la cual está asociada a la dieta con el id recibido en el URL.
	 *
	 * @param dietaId El id de la dieta de la cual se busca la receta.
	 * @param recetaId   El id de la receta que se busca.
	 * @return {@link RecetaDetailDTO} - La receta correspondiente asociada a la dieta.
	 */
	@GetMapping(value = "/{dietaId}/recetas/{recetaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public RecetaDetailDTO getReceta(@PathVariable("dietaId") Long dietaId, @PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException, IllegalOperationException {
		RecetaEntity recetaEntity = dietaRecetaService.getReceta(dietaId, recetaId);
		return modelMapper.map(recetaEntity, RecetaDetailDTO.class);
	}
}