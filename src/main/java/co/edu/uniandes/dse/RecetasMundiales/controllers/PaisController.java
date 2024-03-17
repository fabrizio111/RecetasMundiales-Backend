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

import co.edu.uniandes.dse.recetasmundiales.dto.PaisDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.PaisDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.PaisEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.PaisService;

@RestController
@RequestMapping("/paises")
public class PaisController {
    @Autowired
	private PaisService paisService;

	@Autowired
	private ModelMapper modelMapper;

	/**
	 * Busca y devuelve todos los paises que existen en la aplicacion.
	 *
	 * @return JSONArray {@link PaisDetailDTO} - Los paises encontrados en la
	 *         aplicación. Si no hay ninguno retorna una lista vacía.
	 */
    @GetMapping
	@ResponseStatus(code = HttpStatus.OK)
	public List<PaisDetailDTO> findAll() {
		List<PaisEntity> paises = paisService.getPaises();
		return modelMapper.map(paises, new TypeToken<List<PaisDetailDTO>>() {
		}.getType());
	}

	/**
	 * Busca el pais con el id asociado recibido en la URL y lo devuelve.
	 *
	 * @param id Identificador del pais que se esta buscando. Este debe ser una
	 *           cadena de dígitos.
	 * @return JSON {@link PaisDetailDTO} - El pais buscado
	 */
	@GetMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.OK)
	public PaisDetailDTO findOne(@PathVariable("id") Long id) throws EntityNotFoundException {
		PaisEntity paisEntity = paisService.getPais(id);
		return modelMapper.map(paisEntity, PaisDetailDTO.class);
	}

	/**
	 * Crea un nuevo pais con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 *
	 * @param paisDTO {@link PaisDTO} - EL pais que se desea guardar.
	 * @return JSON {@link PaisDTO} - El pais guardado con el atributo id
	 *         autogenerado.
	 * @throws IllegalOperationException 
	 */
	@PostMapping
	@ResponseStatus(code = HttpStatus.CREATED)
	public PaisDTO create(@RequestBody PaisDTO paisDTO) throws IllegalOperationException {
		PaisEntity paisEntity = paisService.createPais(modelMapper.map(paisDTO, PaisEntity.class));
		return modelMapper.map(paisEntity, PaisDTO.class);
	}

	/**
	 * Actualiza el pais con el id recibido en la URL con la información que se
	 * recibe en el cuerpo de la petición.
	 *
	 * @param id     Identificador del pais que se desea actualizar. Este debe ser
	 *               una cadena de dígitos.
	 * @param paisDTO {@link PaisDTO} El pais que se desea guardar.
	 */
	@PutMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.OK)
	public PaisDTO update(@PathVariable("id") Long id, @RequestBody PaisDTO paisDTO)
			throws EntityNotFoundException, IllegalOperationException {
		PaisEntity paisEntity = paisService.updatePais(id, modelMapper.map(paisDTO, PaisEntity.class));
		return modelMapper.map(paisEntity, PaisDTO.class);
	}

	/**
	 * Borra el pais con el id asociado recibido en la URL.
	 *
	 * @param id Identificador del pais que se desea borrar. Este debe ser una
	 *           cadena de dígitos.
	 */
	@DeleteMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void delete(@PathVariable("id") Long id) throws EntityNotFoundException, IllegalOperationException {
		paisService.deletePais(id);
	}
}

