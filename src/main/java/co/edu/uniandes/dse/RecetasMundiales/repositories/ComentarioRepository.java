package co.edu.uniandes.dse.recetasmundiales.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.ComentarioEntity;

/**
 *
 * @author Juan Miguel Manrique 
 */

@Repository
public interface ComentarioRepository extends JpaRepository<ComentarioEntity, Long>{

}
