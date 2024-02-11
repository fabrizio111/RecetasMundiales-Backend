package co.edu.uniandes.dse.RecetasMundiales.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.ComentarioEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.UsuarioEntity;

@Repository
public interface ComentarioRepository extends JpaRepository<ComentarioEntity, Long>{
    List<ComentarioEntity> findByUsuario(UsuarioEntity usuario);;
}
