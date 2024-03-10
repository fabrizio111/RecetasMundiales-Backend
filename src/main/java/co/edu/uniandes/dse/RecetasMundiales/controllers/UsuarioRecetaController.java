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
import co.edu.uniandes.dse.RecetasMundiales.services.UsuarioRecetaService;

/**
 * Clase que implementa el recurso "usuarios/{id}/recetas".
 *
 * @author ISIS2603
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioRecetaController {

	@Autowired
	private UsuarioRecetaService usuarioRecetaService;

	@Autowired
	private ModelMapper modelMapper;

	/**
	 * Busca y devuelve la receta con el ID recibido en la URL, relativo a un usuario.
	 *
	 * @param usuarioId El ID del usuario del cual se busca la receta
	 * @param recetaId   El ID de la receta que se busca
	 * @return {@link RecetaDetailDTO} - La receta encontrada en el usuario.
	 */
	@GetMapping(value = "/{usuarioId}/recetas/{recetaId}")
	@ResponseStatus(code = HttpStatus.OK)
	public RecetaDetailDTO getReceta(@PathVariable("usuarioId") Long usuarioId, @PathVariable("recetaId") Long recetaId)
			throws EntityNotFoundException, IllegalOperationException {
		RecetaEntity recetaEntity = usuarioRecetaService.getReceta(usuarioId, recetaId);
		return modelMapper.map(recetaEntity, RecetaDetailDTO.class);
	}

	/**
	 * Busca y devuelve todos las recetas que existen en un usuario.
	 *
	 * @param authorsId El ID del usuario del cual se buscan las recetas
	 * @return JSONArray {@link BookDetailDTO} - Las recetas encontradas en el usuario.
	 *         Si no hay ninguno retorna una lista vacía.
	 */
	@GetMapping(value = "/{authorId}/books")
	@ResponseStatus(code = HttpStatus.OK)
	public List<RecetaDetailDTO> getRecetas(@PathVariable("usuarioId") Long usuarioId) throws EntityNotFoundException {
		List<RecetaEntity> recetaEntity = usuarioRecetaService.getRecetas(usuarioId);
		return modelMapper.map(recetaEntity, new TypeToken<List<RecetaDetailDTO>>() {
		}.getType());
	}

	
}
