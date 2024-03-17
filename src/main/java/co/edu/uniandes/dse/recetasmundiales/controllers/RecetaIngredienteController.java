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

import co.edu.uniandes.dse.recetasmundiales.dto.IngredienteDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.IngredienteDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.IngredienteEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.RecetaIngredienteService;

@RestController
@RequestMapping("/recetas")
public class RecetaIngredienteController {

	@Autowired
	private RecetaIngredienteService recetaIngredienteService;

	@Autowired
	private ModelMapper modelMapper;

	/**
	 * Asocia una receta existente y un ingrediente existente.
	 *
	 * @param recetaId      El id de la receta que se va a asociar al ingrediente.
	 * @param ingredienteId El id del ingrediente que se va a asociar a la receta.
	 * @return JSON {@link IngredienteDTO} - El ingrediente asociado a la receta.
	 */
	@PostMapping(value = "/{recetaId}/ingredientes/{ingredienteId}")
	@ResponseStatus(code = HttpStatus.OK)
	public IngredienteDTO addIngrediente(@PathVariable("recetaId") Long recetaId,
			@PathVariable("ingredienteId") Long ingredienteId)
			throws EntityNotFoundException {
		IngredienteEntity ingredienteEntity = recetaIngredienteService.addIngrediente(recetaId, ingredienteId);
		return modelMapper.map(ingredienteEntity, IngredienteDetailDTO.class);
	}

	/**
	 * Busca y devuelve todos los ingredientes asociados a la receta con el id
	 * recibido en el URL.
	 *
	 * @param recetaId El id de la receta de la cual se buscan los ingredientes.
	 * @return JSONArray {@link IngredienteDetailDTO} - Los ingredientes asociados a
	 *         la receta. Si no hay ninguno retorna una lista vacía.
	 */
	@GetMapping(value = "/{recetaId}/ingredientes")
	@ResponseStatus(code = HttpStatus.OK)
	public List<IngredienteDetailDTO> getIngredientes(@PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException {
		List<IngredienteEntity> ingredienteEntity = recetaIngredienteService.getIngredientes(recetaId);
		return modelMapper.map(ingredienteEntity, new TypeToken<List<IngredienteDetailDTO>>() {
		}.getType());
	}

	/**
	 * Busca y devuelve el ingrediente con el id recibido en el URL que está
	 * asociado a la receta con el id recibido en el URL.
	 *
	 * @param recetaId      El id de la receta de la cual se busca el ingrediente.
	 * @param ingredienteId El id del ingrediente que se busca en la receta.
	 * @return {@link IngredienteDetailDTO} - El ingrediente encontrado en la
	 *         receta.
	 */
	@GetMapping(value = "/{recetaId}/ingredientes/{ingredienteId}")
	@ResponseStatus(code = HttpStatus.OK)
	public IngredienteDetailDTO getIngrediente(@PathVariable("recetaId") Long recetaId,
			@PathVariable("ingredienteId") Long ingredienteId)
			throws EntityNotFoundException, IllegalOperationException {
		IngredienteEntity ingredienteEntity = recetaIngredienteService.getIngrediente(recetaId, ingredienteId);
		return modelMapper.map(ingredienteEntity, IngredienteDetailDTO.class);
	}

	/**
	 * Actualiza la lista de ingredientes de una receta con la lista que se recibe
	 * en el cuerpo de la petición.
	 *
	 * @param recetaId     El id de la receta a la cual se le va a actualizar la
	 *                     lista de ingredientes.
	 * @param ingredientes JSONArray {@link IngredienteDTO} - La lista de
	 *                     ingredientes que se quiere guardar.
	 * @return JSONArray {@link IngredienteDTO} - La lista actualizada.
	 */
	@PutMapping(value = "/{recetaId}/ingredientes")
	@ResponseStatus(code = HttpStatus.OK)
	public List<IngredienteDTO> replaceIngredientes(@PathVariable("recetaId") Long recetaId,
			@RequestBody List<IngredienteDTO> ingredientes)
			throws EntityNotFoundException {
		List<IngredienteEntity> entities = modelMapper.map(ingredientes, new TypeToken<List<IngredienteEntity>>() {
		}.getType());
		List<IngredienteEntity> ingredienteList = recetaIngredienteService.replaceIngredientes(recetaId, entities);
		return modelMapper.map(ingredienteList, new TypeToken<List<IngredienteDTO>>() {
		}.getType());

	}

	/**
	 * Elimina la asociación entre la receta y el ingrediente recibidos en el URL.
	 *
	 * @param recetaId      El id de la receta a la cual se le va a desasociar el
	 *                      ingrediente.
	 * @param ingredienteId El id del ingrediente que se va a desasociar de la
	 *                      receta.
	 */
	@DeleteMapping(value = "/{recetaId}/ingredientes/{ingredienteId}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void removeIngrediente(@PathVariable("recetaId") Long recetaId,
			@PathVariable("ingredienteId") Long ingredienteId)
			throws EntityNotFoundException {
		recetaIngredienteService.removeIngrediente(recetaId, ingredienteId);
	}

}