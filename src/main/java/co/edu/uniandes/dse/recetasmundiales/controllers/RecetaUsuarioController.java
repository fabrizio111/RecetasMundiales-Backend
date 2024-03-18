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

import co.edu.uniandes.dse.recetasmundiales.dto.RecetaDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.UsuarioDTO;
import co.edu.uniandes.dse.recetasmundiales.dto.UsuarioDetailDTO;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.recetasmundiales.services.RecetaUsuarioService;

/**
 * Clase que implementa el recurso "recetas/{id}/usuario".
 *
 */
@RestController
@RequestMapping("/usuarios")
public class RecetaUsuarioController {

	@Autowired
	private RecetaUsuarioService recetaUsuarioService;

	@Autowired
	private ModelMapper modelMapper;

	/**
	 * Busca y devuelve el usuario con el ID recibido en la URL, relativo a una receta.
	 *
	 * @param recetaId El ID de la receta del cual se busca el Usuario
	 * @param usuarioId   El ID del usuario que se busca
	 * @return {@link UsuarioDetailDTO} - El usuario encontrado en la receta.
	 */
	@GetMapping(value = "/{usuarioId}/recetas/{recetaId}/usuarios")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDetailDTO getUsuario(@PathVariable("recetaId") Long recetaId, @PathVariable("usuarioId") Long usuarioId)
            throws EntityNotFoundException, IllegalOperationException {
        UsuarioEntity usuarioEntity = recetaUsuarioService.getUsuario(recetaId, usuarioId);
        return modelMapper.map(usuarioEntity, UsuarioDetailDTO.class);
    }

	/**
	 * Busca y devuelve todas las recetas que existen en un usuario.
	 *
	 * @param usuarioId El ID del usuario del cual se buscan las recetas
	 * @return JSONArray {@link RecetaDetailDTO} - Las recetas encontrados en el usuario.
	 *         Si no hay ninguno retorna una lista vacía.
	 */
	@GetMapping(value = "/{usuarioId}/recetas-usuario")
    @ResponseStatus(code = HttpStatus.OK)
    public List<RecetaDetailDTO> getRecetas(@PathVariable("usuarioId") Long usuarioId) throws EntityNotFoundException {
        List<RecetaEntity> recetaEntity = recetaUsuarioService.getRecetas(usuarioId);
        return modelMapper.map(recetaEntity, new TypeToken<List<RecetaDetailDTO>>() {}.getType());
    }

	/**
	 * Asocia una receta existente con un usuario existente
	 *
	 * @param recetaId El ID de la receta al cual se le va a asociar el usuario
	 * @param usuarioId   El ID del usuario que se asocia
	 * @return JSON {@link UsuarioDetailDTO} - El usuario asociado.
	 */
	@PostMapping(value = "/{usuarioId}/recetas/{recetaId}/usuarios")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDetailDTO addUsuario(@PathVariable("usuarioId") Long usuarioId, @PathVariable("recetaId") Long recetaId)
            throws EntityNotFoundException {
        UsuarioEntity usuarioEntity = recetaUsuarioService.addUsuario(recetaId, usuarioId);
        return modelMapper.map(usuarioEntity, UsuarioDetailDTO.class);
    }

	/**
     * Reemplaza la instancia de Usuario asociada a una Receta.
     *
     * @param recetaId  Identificador de la receta que se está actualizando. Este debe
     *                  ser una cadena de dígitos.
     * @param usuarioDTO El usuario que será de la receta.
     * @return JSON {@link RecetaDetailDTO} - La receta actualizada con su usuario.
	 * @throws IllegalOperationException 
     */
    @PutMapping(value = "/{usuarioId}/recetas/{recetaId}/usuarios")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDTO replaceUsuario(@PathVariable("usuarioId") Long usuarioId, @PathVariable("recetaId") Long recetaId, @RequestBody UsuarioDTO usuarioDTO)
            throws EntityNotFoundException, IllegalOperationException {
        UsuarioEntity usuarioEntity = recetaUsuarioService.replaceUsuarios(recetaId, usuarioDTO.getId());
        return modelMapper.map(usuarioEntity, UsuarioDTO.class);
    }


	/**
	 * Elimina la conexión entre la receta y el usuario recibidos en la URL.
	 *
	 * @param usuarioId El ID del usuario al cual se le va a desasociar de la recta
	 * @param recetaId   El ID de la receta que se desasocia
	 */
	@DeleteMapping(value = "/{usuarioId}/recetas/{recetaId}/usuarios")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void removeReceta(@PathVariable("usuarioId") Long usuarioId, @PathVariable("recetaId") Long recetaId)
            throws EntityNotFoundException {
        recetaUsuarioService.removeRecetaFromUsuario(usuarioId, recetaId);
    }
}