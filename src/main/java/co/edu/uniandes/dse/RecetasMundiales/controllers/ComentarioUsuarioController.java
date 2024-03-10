package co.edu.uniandes.dse.RecetasMundiales.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.RecetasMundiales.dto.UsuarioDTO;
import co.edu.uniandes.dse.RecetasMundiales.dto.UsuarioDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.ComentarioUsuarioService;

@RestController
@RequestMapping("/comentarios")
public class ComentarioUsuarioController {

    @Autowired
    private ComentarioUsuarioService comentarioUsuarioService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * Asocia un Usuario a un Comentario.
     *
     * @param comentarioId Identificador del comentario que se está actualizando. Este debe ser una cadena de dígitos.
     * @param usuarioId El ID del usuario que se asociará al comentario.
     * @return UsuarioDTO - El usuario asociado al comentario.
     */
    @PutMapping(value = "/{comentarioId}/usuario/{usuarioId}")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDTO addUsuario(@PathVariable("comentarioId") Long comentarioId, @PathVariable("usuarioId") Long usuarioId)
            throws EntityNotFoundException {
        UsuarioEntity usuarioEntity = comentarioUsuarioService.addUsuario(comentarioId, usuarioId);
        return modelMapper.map(usuarioEntity, UsuarioDTO.class);
    }

    /**
     * Consulta el usuario asociado a un Comentario.
     *
     * @param comentarioId Identificador del comentario. Este debe ser una cadena de dígitos.
     * @return UsuarioDTO - El usuario asociado al comentario.
     */
    @GetMapping(value = "/{comentarioId}/usuario")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDetailDTO getUsuario(@PathVariable("comentarioId") Long comentarioId, @PathVariable("usuarioId") Long usuarioId) 
        throws EntityNotFoundException, IllegalOperationException {
		UsuarioEntity usuarioEntity = comentarioUsuarioService.getUsuario(comentarioId, usuarioId);
		return modelMapper.map(usuarioEntity, UsuarioDetailDTO.class);
	}

    /**
     * Reemplaza el usuario asociado a un Comentario.
     *
     * @param comentarioId Identificador del comentario que se está actualizando. Este debe ser una cadena de dígitos.
     * @param usuarioId El nuevo ID del usuario que se asociará al comentario.
     * @return UsuarioDTO - El nuevo usuario asociado al comentario.
     */
    @PutMapping(value = "/{comentarioId}/usuario")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDTO replaceUsuario(@PathVariable("comentarioId") Long comentarioId, @RequestBody Long usuarioId) throws EntityNotFoundException {
        UsuarioEntity usuarioEntity = comentarioUsuarioService.replaceUsuario(comentarioId, usuarioId);
        return modelMapper.map(usuarioEntity, UsuarioDTO.class);
    }

    /**
     * Elimina la asociación de un usuario con un Comentario.
     *
     * @param comentarioId Identificador del comentario del cual se desasociará el usuario. Este debe ser una cadena de dígitos.
     */
    @DeleteMapping(value = "/{comentarioId}/usuario")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void removeUsuario(@PathVariable("comentarioId") Long comentarioId) throws EntityNotFoundException {
        comentarioUsuarioService.removeUsuario(comentarioId);
    }
}

