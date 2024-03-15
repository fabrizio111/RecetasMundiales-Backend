package co.edu.uniandes.dse.RecetasMundiales.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.RecetasMundiales.dto.DietaDTO;
import co.edu.uniandes.dse.RecetasMundiales.dto.DietaDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.DietaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.services.RecetaDietaService;

@RestController
@RequestMapping("/recetas")
public class RecetaDietaController {

    @Autowired
    private RecetaDietaService recetaDietaService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Asocia una receta existente y una dieta existente.
	 *
	 * @param dietaId El id de la dieta que se va a asociar la receta.
	 * @param recetaId El id de la receta que se va a asociar a la dieta.
	 * @return JSON {@link DietaDTO} - La dieta asociada a la receta.
	 */
	@PostMapping(value = "/{recetaId}/dietas/{dietaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public DietaDTO addDieta(@PathVariable("recetaId") Long recetaId, @PathVariable("dietaId") Long dietaId)
			throws EntityNotFoundException {
		DietaEntity dietaEntity = recetaDietaService.addDieta(recetaId, dietaId);
		return modelMapper.map(dietaEntity, DietaDTO.class);
	}

    /**
	 * Busca y devuelve la dieta de la receta con el id recibido en el URL.
	 *
	 * @param recetaId El id de la receta de la cual se busca la dieta.
	 * @return {@link DietaDetailDTO} - La dieta encontrada en la receta.
	 */
	@GetMapping(value = "/{recetaId}/dieta")
	@ResponseStatus(code = HttpStatus.OK)
	public DietaDetailDTO getDieta(@PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException{
		DietaEntity dietaEntity = recetaDietaService.getDieta(recetaId);
		return modelMapper.map(dietaEntity, DietaDetailDTO.class);
	}

    /**
	 * Elimina la asociación entre la receta recibida en el URL y la dieta correspondiente.
	 *
	 * @param recetaId El id de la receta a la cual se le va a desasociar la dieta.
	 */
	@DeleteMapping(value = "/{recetaId}/dieta")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void removeDieta(@PathVariable("recetaId") Long recetaId) throws EntityNotFoundException {
		recetaDietaService.removeDieta(recetaId);
	}
}