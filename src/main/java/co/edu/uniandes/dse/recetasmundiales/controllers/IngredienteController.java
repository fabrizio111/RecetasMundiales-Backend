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
import co.edu.uniandes.dse.recetasmundiales.services.IngredienteService;

@RestController
@RequestMapping("/ingredientes")
public class IngredienteController {

	@Autowired
	private IngredienteService ingredienteService;

	@Autowired
	private ModelMapper modelMapper;

	/**
	 * Busca y devuelve todos los ingredientes que existen en la aplicacion.
	 *
	 * @return JSONArray {@link IngredienteDetailDTO} - Los ingredientes encontrados
	 *         en la
	 *         aplicación. Si no hay ninguno retorna una lista vacía.
	 */
	@GetMapping
	@ResponseStatus(code = HttpStatus.OK)
	public List<IngredienteDetailDTO> findAll() {
		List<IngredienteEntity> ingredientes = ingredienteService.getIngredientes();
		return modelMapper.map(ingredientes, new TypeToken<List<IngredienteDetailDTO>>() {
		}.getType());
	}

	/**
	 * Busca el ingrediente con el id asociado recibido en la URL y lo devuelve.
	 *
	 * @param id Identificador del ingrediente que se esta buscando. Este debe ser
	 *           una
	 *           cadena de dígitos.
	 * @return JSON {@link IngredienteDetailDTO} - El ingrediente buscado
	 */
	@GetMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.OK)
	public IngredienteDetailDTO findOne(@PathVariable("id") Long id) throws EntityNotFoundException {
		IngredienteEntity ingredienteEntity = ingredienteService.getIngrediente(id);
		return modelMapper.map(ingredienteEntity, IngredienteDetailDTO.class);
	}

	/**
	 * Crea un nuevo ingrediente con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 *
	 * @param ingredienteDTO {@link IngredienteDTO} - EL ingrediente que se desea
	 *                       guardar.
	 * @return JSON {@link IngredienteDTO} - El ingrediente guardado con el atributo
	 *         id
	 *         autogenerado.
	 * @throws IllegalOperationException
	 */
	@PostMapping
	@ResponseStatus(code = HttpStatus.CREATED)
	public IngredienteDTO create(@RequestBody IngredienteDTO ingredienteDTO) throws IllegalOperationException {
		IngredienteEntity ingredienteEntity = ingredienteService
				.createIngrediente(modelMapper.map(ingredienteDTO, IngredienteEntity.class));
		return modelMapper.map(ingredienteEntity, IngredienteDTO.class);
	}

	/**
	 * Actualiza el ingrediente con el id recibido en la URL con la información que
	 * se
	 * recibe en el cuerpo de la petición.
	 *
	 * @param id          Identificador del ingrediente que se desea actualizar.
	 *                    Este debe ser
	 *                    una cadena de dígitos.
	 * @param ingrediente {@link IngredienteDTO} El ingrediente que se desea
	 *                    guardar.
	 */
	@PutMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.OK)
	public IngredienteDTO update(@PathVariable("id") Long id, @RequestBody IngredienteDTO ingredienteDTO)
			throws EntityNotFoundException {
		IngredienteEntity ingredienteEntity = ingredienteService.updateIngrediente(id,
				modelMapper.map(ingredienteDTO, IngredienteEntity.class));
		return modelMapper.map(ingredienteEntity, IngredienteDTO.class);
	}

	/**
	 * Borra el ingrediente con el id asociado recibido en la URL.
	 *
	 * @param id Identificador del ingrediente que se desea borrar. Este debe ser
	 *           una
	 *           cadena de dígitos.
	 */
	@DeleteMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void delete(@PathVariable("id") Long id) throws EntityNotFoundException, IllegalOperationException {
		ingredienteService.deleteIngrediente(id);
	}

}
