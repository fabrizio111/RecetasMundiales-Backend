package co.edu.uniandes.dse.RecetasMundiales.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.RecetasMundiales.entities.IngredienteEntity;
import java.util.List;


@Repository
public interface IngredienteRepository extends JpaRepository<IngredienteEntity, Long> {
    List<IngredienteEntity> findByNombre(String nombre);
    
}
