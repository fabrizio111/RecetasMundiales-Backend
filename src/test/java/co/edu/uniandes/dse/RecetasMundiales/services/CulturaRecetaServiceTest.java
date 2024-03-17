package co.edu.uniandes.dse.recetasmundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.recetasmundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.recetasmundiales.entities.RecetaEntity;
import co.edu.uniandes.dse.recetasmundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.recetasmundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(RecetaCulturaService.class)
public class CulturaRecetaServiceTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired 
    private RecetaCulturaService recetaCulturaService;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<RecetaEntity> recetasList = new ArrayList<>();

	private List<CulturaEntity> culturasList = new ArrayList<>();

    @BeforeEach
	void setUp() {
		clearData();
		insertData();
	}

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from PaisEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from RecetaEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
	}

    private void insertData() {
		for (int i = 0; i < 3; i++) {
            CulturaEntity cultura = factory.manufacturePojo(CulturaEntity.class);
            entityManager.persist(cultura);
            culturasList.add(cultura);
        }
        for (int i = 0; i < 3; i++) {
            RecetaEntity receta = factory.manufacturePojo(RecetaEntity.class);
            entityManager.persist(receta);
            recetasList.add(receta);
            if (i == 0) {
                culturasList.get(i).setRecetas(recetasList);
                receta.getCulturas().add(culturasList.get(i));
            }
        }
    }

    @Test
    void testGetCultura() throws EntityNotFoundException, IllegalOperationException {
        RecetaEntity entity = recetasList.get(0);
        CulturaEntity culturaEntity = culturasList.get(0);

        CulturaEntity ans = recetaCulturaService.getCultura(entity.getId(), culturaEntity.getId());
        assertEquals(culturaEntity.getId(), ans.getId());
        assertEquals(culturaEntity.getRecetas(), ans.getRecetas());
        assertEquals(culturaEntity.getNombre(), ans.getNombre());
        assertEquals(culturaEntity.getDescripcion(), ans.getDescripcion());
        assertEquals(culturaEntity.getUrlFoto(), ans.getUrlFoto());
    }

    @Test
    void testGetInvalidCultura() {
        assertThrows(EntityNotFoundException.class, ()->{
            recetaCulturaService.getCultura(recetasList.get(0).getId(), 0L);
        });
    }

    @Test
    void testGetCulturaInvalidReceta() {
        assertThrows(EntityNotFoundException.class, () -> {
            CulturaEntity culturaEntity = culturasList.get(0);
            recetaCulturaService.getCultura(0L, culturaEntity.getId());
        });
    }
}

