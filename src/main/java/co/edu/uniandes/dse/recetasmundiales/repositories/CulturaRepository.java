package co.edu.uniandes.dse.recetasmundiales.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;

/**
 *
 * @author Manuel Santiago Prieto 
 */

@Repository
public interface CulturaRepository extends JpaRepository<CulturaEntity, Long> {

    List<CulturaEntity> findByNombre(String nombre);
    List<CulturaEntity> findByNombreContaining(String nombre);
}

