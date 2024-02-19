package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.List;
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
public class RecetaComentarioService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private ComentarioRepository comentarioRepository;

    //Consultar todos los comentarios de una receta.
    @Transactional
    public List<ComentarioEntity> getComentarios(Long recetaId) throws EntityNotFoundException{
        log.info("Inicia proceso de consultar todos los comentarios de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        if(recetaEntity.isEmpty())
            throw new EntityNotFoundException("Receta is not found");
        log.info("Termina proceso de consultar todos los comentarios de la receta con id = {0}", recetaId);
        return recetaEntity.get().getComentarios();
    }

    
    //Consultar un comentario específico de una receta.
    @Transactional
    public ComentarioEntity getComentario(Long recetaId, Long comentarioId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar un comentario de la receta con id = {0}", recetaId);
        Optional<RecetaEntity> recetaEntity = recetaRepository.findById(recetaId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);

        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        if (recetaEntity.isEmpty())
            throw new EntityNotFoundException("Receta is not found");

        log.info("Termina proceso de consultar un comentario de la receta con id = {0}", recetaId);
        if(recetaEntity.get().getComentarios().contains(comentarioEntity.get()))
            return comentarioEntity.get();
        else
            throw new IllegalOperationException("Las entidades solicitadas no tienen una relación entre sí");
    }
    
}
