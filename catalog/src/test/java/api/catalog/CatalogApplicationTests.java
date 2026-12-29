package api.catalog;

import api.catalog.domain.ProductCategory;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class CatalogApplicationTests {

	@Test
	void readsSeededProductCategory(@Autowired EntityManager entityManager) {
		ProductCategory category = entityManager.createQuery(
				"select p.category from Product p where p.id = 1 and p.name = 'Paracetamol'",
				ProductCategory.class).getSingleResult();

		assertEquals(ProductCategory.MEDICATION, category);
	}

}
