package co.edu.uniandes.dse.recetasmundiales.repositories;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;

/**
 *
 * @author Miguel Vega
 */

@Repository
public interface RecetaRepository extends JpaRepository <RecetaEntity, Long>{
    @Query("SELECT DISTINCT re FROM RecetaEntity re JOIN re.ingredientes ing WHERE ing.nombre LIKE %:ingrediente%")
    List<RecetaEntity> findByIngrediente(@Param("ingrediente") String ingrediente);
}