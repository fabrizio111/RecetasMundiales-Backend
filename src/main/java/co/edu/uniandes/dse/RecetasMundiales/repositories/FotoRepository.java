package co.edu.uniandes.dse.recetasmundiales.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.FotoEntity;

/**
 * 
 * 
 *
 * @author Fabrizio Corzo
 */

@Repository
public interface FotoRepository extends JpaRepository<FotoEntity, Long> {
    FotoEntity findByRecetaIdAndId(Long recetaId, Long id);
}
