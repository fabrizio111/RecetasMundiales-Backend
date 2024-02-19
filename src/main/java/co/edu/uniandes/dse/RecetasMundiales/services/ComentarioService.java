package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.ComentarioRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ComentarioService {

    @Autowired
    private ComentarioRepository comentarioRepository;

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
	 * Se encarga de crear un Comentario en la base de datos.
	 *
	 * @param comentarioEntity Objeto de ComentarioEntity con los datos nuevos
	 * @param recetaId     id de la Receta el cual sera padre del nuevo Review.
	 * @return Objeto de ComentarioEntity con los datos nuevos y su ID.
	 * @throws EntityNotFoundException si la receta no existe.
	 *
	 */
	@Transactional
	public ComentarioEntity createComentario(ComentarioEntity comentarioEntity) throws EntityNotFoundException, IllegalOperationException {
		log.info("Inicia proceso de crear comentario");

		if (comentarioEntity.getCalificacion() == null || comentarioEntity.getCalificacion() > 5 || comentarioEntity.getCalificacion() < 1 )
			throw new IllegalOperationException("Comentario is not valid");

		if (comentarioEntity.getContenido() == null || comentarioEntity.getContenido().equals(""))
            throw new IllegalOperationException("Contenido is not valid");

        Date fechaActual = new Date(); // Obtiene la fecha y hora actual del sistema
        if (comentarioEntity.getFechaPublicacion() != null && comentarioEntity.getFechaPublicacion().after(fechaActual)) {
            throw new IllegalOperationException("Fecha de publicación is not valid");
        }
        //Asociacion Usuario
        if (comentarioEntity.getUsuario() == null)
            throw new IllegalOperationException("Usuario is not valid");
    
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(comentarioEntity.getUsuario().getId());
        if (usuarioEntity.isEmpty())
            throw new EntityNotFoundException("Usuario is not found");
		
        // Asociación Receta
        if(comentarioEntity.getReceta() == null)
            throw new IllegalOperationException("Receta is not valid");
        
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(comentarioEntity.getReceta().getId());
        if (recetaEntity.isEmpty()) 
            throw new EntityNotFoundException("Receta is not found");

        comentarioEntity.setUsuario(usuarioEntity.get());
        comentarioEntity.setReceta(recetaEntity.get());
        log.info("Termina proceso de crear comentario");
        return comentarioRepository.save(comentarioEntity);
	}

    @Transactional
    public List<ComentarioEntity> getComentarios(){
        log.info("Inicia proceso de consultar todos los comentarios");
        return comentarioRepository.findAll();
    }

    @Transactional
    public ComentarioEntity getComentario(Long id) throws EntityNotFoundException{
        log.info("Inicia proceso de consultar comentario con id = {0}", id);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(id);
        if (comentarioEntity.isEmpty()) 
            throw new EntityNotFoundException("Comentario is not found");
        log.info("Termina proceso de consultar comentario con id = {0}", id);
        return comentarioEntity.get();
        
    }

    @Transactional
    public ComentarioEntity updateComentario(Long comentarioId, ComentarioEntity comentario) throws EntityNotFoundException, IllegalOperationException{
        log.info("Inicia proceso de actualizar comentario con id = {0}", comentarioId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty()) 
            throw new EntityNotFoundException("Comentario is not found");

        if (comentario.getCalificacion() == null || comentario.getCalificacion() > 5 || comentario.getCalificacion() < 1)
            throw new IllegalOperationException("Calificacion is not valid");
            
        if (comentario.getContenido() == null || comentario.getContenido().equals(""))
            throw new IllegalOperationException("Descripcion is not valid");

        // Asociación Usuario
        if(comentario.getUsuario() == null)
            throw new IllegalOperationException("Usuario is not valid");

        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(comentario.getUsuario().getId());
        if (usuarioEntity.isEmpty()) 
            throw new EntityNotFoundException("Usuario is not found");
        
        // Asociación Receta
        if(comentario.getReceta() == null)
            throw new IllegalOperationException("Receta is not valid");
        
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(comentario.getReceta().getId());
        if (recetaEntity.isEmpty()) 
            throw new EntityNotFoundException("Receta is not found");

        comentario.setId(comentarioId);
        comentario.setUsuario(usuarioEntity.get());
        comentario.setReceta(recetaEntity.get());
        log.info("Termina proceso de actualizar comentario con id = {0}", comentarioId);
        return comentarioRepository.save(comentario);
    }


    @Transactional
    public void deleteComentario(Long comentarioId) throws EntityNotFoundException, IllegalOperationException{
        log.info("Inicia proceso de borrar el comentario con id = {0}", comentarioId);
        Optional <ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        comentarioRepository.deleteById(comentarioId);
        log.info("Termina proceso de borrar el libro con id = {0}", comentarioId);
    }

}