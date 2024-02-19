package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.ComentarioRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ComentarioUsuarioService {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    ComentarioRepository comentarioRepository;

    //Agregar un comentario a un usuario
    @Transactional
    public ComentarioEntity addComentario(Long comentarioId, Long usuarioId) throws EntityNotFoundException{
        log.info("Inicia proceso de asociar un comentario a el usuario con id = " + usuarioId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty()){
            throw new EntityNotFoundException("Comentario is not found");
        }
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
        if (usuarioEntity.isEmpty()){
            throw new EntityNotFoundException("Usuario is not found");
        }
        usuarioEntity.get().getComentarios().add(comentarioEntity.get());
        log.info("Termina proceso de asociar un comentario a el usuario con id = {0}", usuarioId);
		return comentarioEntity.get();
    }

    //Consultar el usuario de un comentario.
    @Transactional
    public UsuarioEntity getUsuario(Long comentarioId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar un usuario del comentario con id = {0}", comentarioId);

        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        UsuarioEntity usuarioEntity = comentarioEntity.get().getUsuario();

        if(usuarioEntity == null){
            throw new EntityNotFoundException("Usuario is not found");
        }

        log.info("Termina proceso de consultar un usuario del comentario con id = {0}", comentarioId);
        return usuarioEntity;
    }

    //Reemplazar el usuario de un comentario.
	@Transactional
	public ComentarioEntity replaceUsuario(Long comentarioId, Long usuarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("Usuario is not found");

		comentarioEntity.get().setUsuario(usuarioEntity.get());
		log.info("Termina proceso de actualizar comentario con id = {0}", comentarioId);

		return comentarioEntity.get();
	}

    //Desasociar el usuario de un comentario.
	@Transactional
	public void removeUsuario(Long comentarioId, Long usuarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar un usuario del comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		usuarioEntity.ifPresent(usuario -> usuario.getComentarios().remove(comentarioEntity.get()));

		comentarioEntity.get().setUsuario(null);
		log.info("Termina proceso de borrar el usuario del comentario con id = {0}", comentarioId);
	}

    
}
