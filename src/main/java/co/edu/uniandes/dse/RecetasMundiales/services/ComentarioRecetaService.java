package co.edu.uniandes.dse.RecetasMundiales.services;

//import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.ComentarioRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.RecetaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ComentarioRecetaService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private ComentarioRepository comentarioRepository;

    //Agregar un comentario a una receta
    @Transactional
    public ComentarioEntity addComentario(Long comentarioId, Long recetaId) throws EntityNotFoundException{
        log.info("Inicia proceso de asociar un comentario a la receta con id = " + recetaId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty()){
            throw new EntityNotFoundException("Comentario is not found");
        }
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()){
            throw new EntityNotFoundException("Receta is not found");
        }
        recetaEntity.get().getComentarios().add(comentarioEntity.get());
        log.info("Termina proceso de asociar un comentario a la receta con id = {0}", recetaId);
		return comentarioEntity.get();
    }

    
    //Consultar la receta de un comentario.
    @Transactional
    public RecetaEntity getReceta(Long comentarioId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar una receta del comentario con id = {0}", comentarioId);

        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        RecetaEntity recetaEntity = comentarioEntity.get().getReceta();

        if(recetaEntity == null){
            throw new EntityNotFoundException("Receta is not found");
        }

        log.info("Termina proceso de consultar una receta del comentario con id = {0}", comentarioId);
        return recetaEntity;
    }

    //Reemplazar la receta de un comentario.
	@Transactional
	public ComentarioEntity replaceReceta(Long comentarioId, Long recetaId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("Receta is not found");

		comentarioEntity.get().setReceta(recetaEntity.get());
		log.info("Termina proceso de actualizar comentario con id = {0}", comentarioId);

		return comentarioEntity.get();
	}

	//Desasociar la receta de un comentario.
	@Transactional
	public void removeReceta(Long comentarioId, Long recetaId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar una receta del comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		recetaEntity.ifPresent(receta -> receta.getComentarios().remove(comentarioEntity.get()));

		comentarioEntity.get().setReceta(null);
		log.info("Termina proceso de borrar la Receta del comentario con id = {0}", comentarioId);
	}
    
}
