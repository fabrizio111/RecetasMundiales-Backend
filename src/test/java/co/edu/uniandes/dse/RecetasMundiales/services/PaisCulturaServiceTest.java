package co.edu.uniandes.dse.RecetasMundiales.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import co.edu.uniandes.dse.RecetasMundiales.entities.CulturaEntity;
import co.edu.uniandes.dse.RecetasMundiales.entities.PaisEntity;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.RecetasMundiales.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
@Import(PaisCulturaService.class)
public class PaisCulturaServiceTest {
    @Autowired
    private PaisCulturaService paisService;

    @Autowired
	private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PaisEntity pais = new PaisEntity();
	private List<CulturaEntity> culturaList = new ArrayList<>();

    @BeforeEach
	void setUp() {
		clearData();
		insertData();
	}

    private void clearData() {
		entityManager.getEntityManager().createQuery("delete from PaisEntity").executeUpdate();
		entityManager.getEntityManager().createQuery("delete from CulturaEntity").executeUpdate();
	}

	/**
	 * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
	 */
	private void insertData() {
		pais = factory.manufacturePojo(PaisEntity.class);
		entityManager.persist(pais);

		for (int i = 0; i < 3; i++) {
			CulturaEntity entity = factory.manufacturePojo(CulturaEntity.class);
			entity.getPaises().add(pais);
			entityManager.persist(entity);
			culturaList.add(entity);
			pais.getCulturas().add(entity);
		}
	}

	/**
	 * Prueba para consultar la lista de culturas de un pais.
	 */
	@Test
	void testGetCulturas() throws EntityNotFoundException {
		List<CulturaEntity> culturaEntities = paisService.getCulturas(pais.getId());

		assertEquals(culturaList.size(), culturaEntities.size());

		for (int i = 0; i < culturaList.size(); i++) {
			assertTrue(culturaEntities.contains(culturaList.get(0)));
		}
	}

	/**
	 * Prueba para consultar la lista de culturas de un pais que no existe.
	 */
	@Test
	void testGetCulturasInvalidPais() {
		assertThrows(EntityNotFoundException.class, () -> {
			paisService.getCulturas(0L);
		});
	}

	/**
	 * Prueba para consultar una cultura de un pais.
	 *
	 * @throws throws EntityNotFoundException, IllegalOperationException
	 */
	@Test
	void testGetCultura() throws EntityNotFoundException, IllegalOperationException {
		CulturaEntity culturaEntity = culturaList.get(0);
		CulturaEntity cultura = paisService.getCultura(pais.getId(), culturaEntity.getId());
		assertNotNull(cultura);

		assertEquals(culturaEntity.getId(), cultura.getId());
		assertEquals(culturaEntity.getNombre(), cultura.getNombre());
		assertEquals(culturaEntity.getDescripcion(), cultura.getDescripcion());
		assertEquals(culturaEntity.getUrlFoto(), cultura.getUrlFoto());
	}

	/**
	 * Prueba para consultar una cultura de un pais que no existe.
	 *
	 * @throws throws EntityNotFoundException
	 */
	@Test
	void testGetCulturaInvalidPais() {
		assertThrows(EntityNotFoundException.class, () -> {
			CulturaEntity culturaEntity = culturaList.get(0);
			paisService.getCultura(0L, culturaEntity.getId());
		});
	}

	/**
	 * Prueba para consultar una cultura que no existe de un pais.
	 *
	 * @throws throws EntityNotFoundException
	 */
	@Test
	void testGetInvalidCultura() {
		assertThrows(EntityNotFoundException.class, () -> {
			paisService.getCultura(pais.getId(), 0L);
		});
	}

	/**
	 * Prueba para consultar una cultura que no está asociada a un pais.
	 *
	 * @throws throws IllegalOperationException
	 */
	@Test
	void testGetCulturaNotAssociatedPais() {
		assertThrows(IllegalOperationException.class, () -> {
			PaisEntity paisEntity = factory.manufacturePojo(PaisEntity.class);
			entityManager.persist(paisEntity);

			CulturaEntity culturaEntity = factory.manufacturePojo(CulturaEntity.class);
			entityManager.persist(culturaEntity);

			paisService.getCultura(paisEntity.getId(), culturaEntity.getId());
		});
	}
}


