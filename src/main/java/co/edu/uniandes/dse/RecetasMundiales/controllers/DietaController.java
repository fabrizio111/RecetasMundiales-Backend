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

import co.edu.uniandes.dse.RecetasMundiales.dto.DietaDTO;
import co.edu.uniandes.dse.RecetasMundiales.dto.DietaDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.DietaService;

@RestController
@RequestMapping("/dietas")
public class DietaController {

    @Autowired
    private DietaService dietaService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Crea una nueva dieta con la información recibida en el cuerpo de la
	 * petición y retorna un objeto idéntico con un id auto-generado por la base
	 * de datos.
	 *
	 * @param dieta {@link DietaDTO} - La dieta que se desea guardar.
	 * @return JSON {@link DietaDTO} - La dieta guardada con el atributo id auto-generado.
	 */
	@PostMapping
	@ResponseStatus(code = HttpStatus.CREATED)
	public DietaDTO create(@RequestBody DietaDTO dietaDTO) throws IllegalOperationException{
		DietaEntity dietaEntity = dietaService.createDieta(modelMapper.map(dietaDTO, DietaEntity.class));
		return modelMapper.map(dietaEntity, DietaDTO.class);
	}

    /**
	 * Busca y devuelve todas las dietas que existen en la aplicación.
	 *
	 * @return JSONArray {@link DietaDetailDTO} - Las dietas encontradas en la
	 *         aplicación. Si no hay ninguna, retorna una lista vacía.
	 */
	@GetMapping
	@ResponseStatus(code = HttpStatus.OK)
	public List<DietaDetailDTO> findAll() {
		List<DietaEntity> dietas = dietaService.getDietas();
		return modelMapper.map(dietas, new TypeToken<List<DietaDetailDTO>>() {
		}.getType());
	}

    /**
	 * Busca y devuelve la dieta con el id recibido en el URL.
	 *
	 * @param dietaId El id de la dieta que se quiere buscar.
	 * @return JSON {@link DietaDetailDTO} - La dieta encontrada en la aplicación.
	 */
	@GetMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.OK)
	public DietaDetailDTO findOne(@PathVariable("id") Long id) throws EntityNotFoundException {
		DietaEntity dietaEntity = dietaService.getDieta(id);
		return modelMapper.map(dietaEntity, DietaDetailDTO.class);
	}

    /**
	 * Actualiza la dieta con el id recibido en el URL usando la información que se
	 * recibe en el cuerpo de la petición.
	 *
	 * @param dietaId El id de la dieta que se desea actualizar.
	 * @param dieta   {@link DietaDTO} La dieta con la información que se desea actualizar.
	 * @return JSON {@link DietaDTO} - La dieta actualizada.
	 */
	@PutMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.OK)
	public DietaDTO update(@PathVariable("id") Long id, @RequestBody DietaDTO dietaDTO)
			throws EntityNotFoundException, IllegalOperationException {
		DietaEntity dietaEntity = dietaService.updateDieta(id, modelMapper.map(dietaDTO, DietaEntity.class));
		return modelMapper.map(dietaEntity, DietaDTO.class);
	}

    /**
	 * Borra la dieta con el id recibido en el URL.
	 *
	 * @param dietaId El id de la dieta que se desea borrar.
	 */
	@DeleteMapping(value = "/{id}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void delete(@PathVariable("id") Long id) throws EntityNotFoundException, IllegalOperationException {
		dietaService.deleteDieta(id);
	}
}
