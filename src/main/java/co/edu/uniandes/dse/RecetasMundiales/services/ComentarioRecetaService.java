package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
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

    //Agregar a un comentario una receta
    @Transactional
    public RecetaEntity addReceta(Long comentarioId, Long recetaId) throws EntityNotFoundException{
        log.info("Inicia proceso de asociar una receta a el comentario con id = {0}" + comentarioId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty()){
            throw new EntityNotFoundException("Comentario is not found");
        }
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if (recetaEntity.isEmpty()){
            throw new EntityNotFoundException("Receta is not found");
        }
        comentarioEntity.get().setReceta(recetaEntity.get());
        log.info("Termina proceso de asociar una receta a el comentario con id = {0}", comentarioId);
		return recetaEntity.get();
    }

    
    //Obtener una receta de un comentario.
    @Transactional
    public RecetaEntity getReceta(Long comentarioId, Long recetaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar una receta del comentario con id = {0}", comentarioId);

        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);

        if(recetaEntity.isEmpty()){
            throw new EntityNotFoundException("Receta is not found");
        }

        log.info("Termina proceso de consultar una receta del comentario con id = {0}", comentarioId);
        if(!(comentarioEntity.get().getReceta() == (recetaEntity.get())))
			throw new IllegalOperationException("La receta no está asociada al comentario");
		
        return recetaEntity.get();
    }

    //Reemplazar la receta de un comentario.
	@Transactional
	public RecetaEntity replaceReceta(Long comentarioId, Long recetaId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar la nueva receta con el comentario de id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
		if (recetaEntity.isEmpty())
			throw new EntityNotFoundException("Receta is not found");

		comentarioEntity.get().setReceta(recetaEntity.get());
		log.info("Termina proceso de actualizar la nueva receta con el comentario de id = {0}", comentarioId);

		return recetaEntity.get();
	}

	//Desasociar la receta de un comentario.
	@Transactional
	public void removeReceta(Long comentarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar una receta del comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

        if (comentarioEntity.get().getReceta() == null)
            throw new EntityNotFoundException("El comentario no tiene receta");

		Optional<RecetaEntity> recetaEntity = recetaRepository.findById(comentarioEntity.get().getReceta().getId());
		recetaEntity.ifPresent(receta -> {
                comentarioEntity.get().setReceta(null);
                receta.getComentarios().remove(comentarioEntity.get());
        });

		log.info("Termina proceso de borrar una receta del comentario con id = {0}", comentarioId);
	}
    
}
