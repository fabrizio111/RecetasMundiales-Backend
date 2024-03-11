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

import co.edu.uniandes.dse.RecetasMundiales.dto.ComentarioDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.ComentarioService;

@RestController
@RequestMapping("/recetas")
public class ComentarioController {

    @Autowired
    private ComentarioService comentarioService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Crea un nuevo comentario con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 *
	 * @param recetaId El ID de la receta del cual se le agrega la el comentario
	 * @param comentario {@link ComentarioDTO} - El comentario que se desea guardar.
	 * @return JSON {@link ComentarioDTO} - El comentario guardado con el atributo id
	 *         autogenerado.
     * @throws IllegalOperationException 
	 */
	@PostMapping(value = "/{recetaId}/{usuarioId}/comentarios")
	@ResponseStatus(code = HttpStatus.CREATED)
	public ComentarioDTO createComentario(@PathVariable("recetaId") Long recetaId,@PathVariable("usuarioId") Long usuarioId,@RequestBody ComentarioDTO comentario)
			throws EntityNotFoundException, IllegalOperationException {
		ComentarioEntity comentarioEntity = modelMapper.map(comentario, ComentarioEntity.class);
		ComentarioEntity newComentario = comentarioService.createComentario(recetaId,usuarioId,comentarioEntity);
		return modelMapper.map(newComentario, ComentarioDTO.class);
	}

    /**
	 * Busca y devuelve todos los comentarios que existen en una receta.
	 *
	 * @param recetaId El ID de la receta del cual se buscan los comentarios
	 * @return JSONArray {@link ComentarioDTO} - Los comentarios encontrados en la receta. Si
	 *         no hay ninguna retorna una lista vacía.
	 */
	@GetMapping(value = "/{recetaId}/comentarios")
	@ResponseStatus(code = HttpStatus.OK)
	public List<ComentarioDTO> getComentariosOfReceta(@PathVariable("recetaId") Long recetaId) throws EntityNotFoundException {
		List<ComentarioEntity> comentarios = comentarioService.getComentariosOfReceta(recetaId);
		return modelMapper.map(comentarios, new TypeToken<List<ComentarioDTO>>() {
		}.getType());
	}

    /**
	 * Busca y devuelve todos los comentarios que existen de un usuario.
	 *
	 * @param usuarioId El ID de el usuario del cual se buscan los comentarios
	 * @return JSONArray {@link ComentarioDTO} - Los comentarios encontrados en el usuario. Si
	 *         no hay ninguna retorna una lista vacía.
	 */
	@GetMapping(value = "/{usuarioId}/comentarios")
	@ResponseStatus(code = HttpStatus.OK)
	public List<ComentarioDTO> getComentariosOfUser(@PathVariable("usuarioId") Long usuarioId) throws EntityNotFoundException {
		List<ComentarioEntity> comentarios = comentarioService.getComentariosOfUser(usuarioId);
		return modelMapper.map(comentarios, new TypeToken<List<ComentarioDTO>>() {
		}.getType());
	}

    /**
	 * Busca y devuelve el comentario con el ID recibido en la URL.
	 *
	 * @param reviewId El ID de la reseña que se busca
	 * @return {@link ReviewDTO} - La reseña encontradas en el libro.
	 */
	@GetMapping(value = "/comentarios/{comentarioId}")
	@ResponseStatus(code = HttpStatus.OK)
	public ComentarioDTO getComentario(@PathVariable("comentarioId") Long comentarioId)
			throws EntityNotFoundException {
		ComentarioEntity entity = comentarioService.getComentario(comentarioId);
		return modelMapper.map(entity, ComentarioDTO.class);
	}

    /**
	 * Actualiza un comentario con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa el objeto actualizado.
	 *
	 * @param recetaId   El ID de la receta del cual se guarda el comentario
	 * @param comentarioId El ID de el comentario que se va a actualizar
	 * @param comentario   {@link ComentarioDTO} - El comentario que se desea guardar.
	 * @return JSON {@link ComentarioDTO} - El comentario actualizada.
	 */
	@PutMapping(value = "/{recetaId}/{usuarioId}/comentarios/{comentarioId}")
	@ResponseStatus(code = HttpStatus.OK)
	public ComentarioDTO updateComentario(@PathVariable("recetaId") Long recetaId, @PathVariable("usuarioId") Long usuarioId,
    @PathVariable("comentarioId") Long comentarioId, @RequestBody ComentarioDTO comentario) throws EntityNotFoundException, IllegalOperationException {
		ComentarioEntity comentarioEntity = modelMapper.map(comentario, ComentarioEntity.class);
		ComentarioEntity newEntity = comentarioService.updateComentario(recetaId, usuarioId, comentarioId, comentarioEntity);
		return modelMapper.map(newEntity, ComentarioDTO.class);
	}

    /**
     * Borra el comentario con el id asociado recibido en la URL.
     *
     * @param recetaId El ID de la receta del cual se va a eliminar el comentario.
     * @param comentarioId El ID de el comentario que se va a eliminar.
     * @throws IllegalOperationException 
     * @throws BusinessLogicException {@link BusinessLogicExceptionMapper} -
     */
	@DeleteMapping(value = "/comentarios/{comentarioId}")
	@ResponseStatus(code = HttpStatus.NO_CONTENT)
	public void deleteComentario(@PathVariable("comentarioId") Long comentarioId)
			throws EntityNotFoundException, IllegalOperationException {
		comentarioService.deleteComentario(comentarioId);
	}
    
    
}
