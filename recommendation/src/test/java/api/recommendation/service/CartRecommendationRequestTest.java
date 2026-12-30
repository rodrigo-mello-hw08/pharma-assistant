package api.recommendation.service;

import api.recommendation.controller.CartRecommendationController;
import api.recommendation.domain.Product;
import api.recommendation.domain.ProductCategory;
import api.recommendation.rag.CartDocumentRetriever;
import api.recommendation.rag.DuplicateIngredientRules;
import api.recommendation.tools.CatalogTools;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CartRecommendationRequestTest {
    private final CatalogTools catalog = mock(CatalogTools.class);
    private final VectorStore store = mock(VectorStore.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new CartRecommendationController(
            new CartRecommendationService(catalog, new CartDocumentRetriever(store), null, null,
                    new DuplicateIngredientRules()))).build();

    @Test
    void searchesUsingProductsFromTheUsersCart() throws Exception {
        var product = new Product(6, "Creme dental", "", ProductCategory.HYGIENE, null, BigDecimal.ONE, null);
        when(catalog.readCart(1, 7)).thenReturn(List.of(product));
        when(store.similaritySearch("Creme dental HYGIENE ")).thenReturn(List.of());
        mvc.perform(request("{\"cartId\":7}")).andExpect(status().isNoContent());
        verify(store).similaritySearch("Creme dental HYGIENE ");
    }

    @Test
    void returnsNoContentForEmptyCart() throws Exception {
        when(catalog.readCart(1, 7)).thenReturn(List.of());
        mvc.perform(request("{\"cartId\":7}")).andExpect(status().isNoContent());
        verify(catalog).readCart(1, 7);
        verifyNoInteractions(store);
    }

    @Test
    void returnsNotFoundForMissingCart() throws Exception {
        when(catalog.readCart(1, 7)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mvc.perform(request("{\"cartId\":7}")).andExpect(status().isNotFound());
    }

    @Test
    void requiresCartId() throws Exception {
        mvc.perform(request("{}")).andExpect(status().isBadRequest());
        verifyNoInteractions(catalog);
    }

    private MockHttpServletRequestBuilder request(String body) {
        return post("/recommendation/cart").header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
