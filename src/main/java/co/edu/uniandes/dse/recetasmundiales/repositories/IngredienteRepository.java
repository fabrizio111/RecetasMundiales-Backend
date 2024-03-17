package co.edu.uniandes.dse.recetasmundiales.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.IngredienteEntity;


/**
 *
 * @author Fabrizio Corzo
 */

@Repository
public interface IngredienteRepository extends JpaRepository<IngredienteEntity, Long> {

    List<IngredienteEntity> findByNombre(String nombre);

}
