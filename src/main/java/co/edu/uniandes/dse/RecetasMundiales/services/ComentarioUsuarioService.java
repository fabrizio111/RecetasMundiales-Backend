package co.edu.uniandes.dse.RecetasMundiales.services;

import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.RecetasMundiales.repositories.ComentarioRepository;
import co.edu.uniandes.dse.RecetasMundiales.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ComentarioUsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ComentarioRepository comentarioRepository;

    //Agregar a un comentario un usuario
    @Transactional
    public UsuarioEntity addUsuario(Long comentarioId, Long usuarioId) throws EntityNotFoundException{
        log.info("Inicia proceso de asociar un usuario a el comentario con id = {0}" + comentarioId);
        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty()){
            throw new EntityNotFoundException("Comentario is not found");
        }
        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
        if (usuarioEntity.isEmpty()){
            throw new EntityNotFoundException("Usuario is not found");
        }
        comentarioEntity.get().setUsuario(usuarioEntity.get());
        log.info("Termina proceso de asociar un usuario a el comentario con id = {0}", comentarioId);
		return usuarioEntity.get();
    }

    //Consultar el usuario de un comentario.
    @Transactional
    public UsuarioEntity getUsuario(Long comentarioId, Long usuarioId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar un usuario del comentario con id = {0}", comentarioId);

        Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
        if (comentarioEntity.isEmpty())
            throw new EntityNotFoundException("Comentario is not found");

        Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);

        if(usuarioEntity.isEmpty()){
            throw new EntityNotFoundException("Usuario is not found");
        }

        log.info("Termina proceso de consultar un usuario del comentario con id = {0}", comentarioId);
        if(!(comentarioEntity.get().getUsuario() == (usuarioEntity.get())))
			throw new IllegalOperationException("El usuario no está asociada al comentario");
		
        return usuarioEntity.get();
    }

    //Reemplazar el usuario de un comentario.
	@Transactional
	public UsuarioEntity replaceUsuario(Long comentarioId, Long usuarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar el usuario del comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(usuarioId);
		if (usuarioEntity.isEmpty())
			throw new EntityNotFoundException("Usuario is not found");

		comentarioEntity.get().setUsuario(usuarioEntity.get());
		log.info("Termina proceso de actualizar el usuario del comentario con id = {0}", comentarioId);

		return usuarioEntity.get();
	}

    //Desasociar el usuario de un comentario.
	@Transactional
	public void removeUsuario(Long comentarioId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar un usuario del comentario con id = {0}", comentarioId);
		Optional<ComentarioEntity> comentarioEntity = comentarioRepository.findById(comentarioId);
		if (comentarioEntity.isEmpty())
			throw new EntityNotFoundException("Comentario is not found");

        if (comentarioEntity.get().getUsuario() == null)
            throw new EntityNotFoundException("El comentario no tiene un usuario asociado");

		Optional<UsuarioEntity> usuarioEntity = usuarioRepository.findById(comentarioEntity.get().getUsuario().getId());
		usuarioEntity.ifPresent(usuario -> {
                comentarioEntity.get().setUsuario(null);
                usuario.getComentarios().remove(comentarioEntity.get());
        });

		log.info("Termina proceso de borrar el usuario del comentario con id = {0}", comentarioId);
	}

    
}
