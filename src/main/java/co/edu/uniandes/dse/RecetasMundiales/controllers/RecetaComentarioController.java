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

import co.edu.uniandes.dse.RecetasMundiales.dto.UsuarioDetailDTO;
import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.services.RecetaComentarioService;


@RestController
@RequestMapping("/recetas")
public class RecetaComentarioController {
    @Autowired
	private RecetaComentarioService recetaComentarioService;

	@Autowired
	private ModelMapper modelMapper;

	@GetMapping(value = "/{recetaId}/comentarios/{comentarioId}")
	@ResponseStatus(code = HttpStatus.OK)
	public UsuarioDetailDTO getComentario(@PathVariable("recetaId") Long recetaId, @PathVariable("comentarioId") Long comentarioId)
			throws EntityNotFoundException, IllegalOperationException {
		ComentarioEntity comentarioEntity = recetaComentarioService.getComentario(recetaId, comentarioId);
		return modelMapper.map(comentarioEntity, UsuarioDetailDTO.class);
	}

	@GetMapping(value = "/{recetaId}/comentarios")
	@ResponseStatus(code = HttpStatus.OK)
	public List<UsuarioDetailDTO> getComentarios(@PathVariable("recetaId") Long recetaId) throws EntityNotFoundException {
		List<ComentarioEntity> comentarioEntity = recetaComentarioService.getComentarios(recetaId);
		return modelMapper.map(comentarioEntity, new TypeToken<List<UsuarioDetailDTO>>() {
		}.getType());
	}
}
