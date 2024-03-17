package co.edu.uniandes.dse.recetasmundiales.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;

/**
 *
 * @author Miguel Vega
 */

@Repository
public interface RecetaRepository extends JpaRepository <RecetaEntity, Long>{

}
