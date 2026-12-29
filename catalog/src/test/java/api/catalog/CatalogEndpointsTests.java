package api.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:catalog_endpoints")
@AutoConfigureMockMvc
class CatalogEndpointsTests {
    private static final String HEADER = "X-User-Id";
    private static final String CREDENTIALS = "{\"login\":\"cliente\",\"password\":\"senha\"}";

    @Autowired
    private MockMvc mvc;

    private ResultActions json(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(APPLICATION_JSON).content(body));
    }

    private void expectError(ResultActions response, int code) throws Exception {
        response.andExpect(status().is(code)).andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.mensagem").isString());
    }

    @Test
    void searchesByPartialNameIgnoringCase() throws Exception {
        mvc.perform(get("/products/search").param("name", " aCe ").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Paracetamol"));
        mvc.perform(get("/products/search").param("name", "a%_").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        expectError(mvc.perform(get("/products/search")), 400);
    }

    @Test
    void searchesByOptionalFilters() throws Exception {
        String path = "/products/search";
        mvc.perform(get(path).header(HEADER, 1)).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(100))).andExpect(jsonPath("$[99].id").value(100));
        mvc.perform(get(path).param("id", "2", "1", "2").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1)).andExpect(jsonPath("$[1].id").value(2));
        mvc.perform(get(path).param("activeIngredient", "CeT").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        mvc.perform(get(path).param("category", "skinCare").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(2));
        mvc.perform(get(path).param("name", "para").param("id", "1", "2").param("category", "medication")
                        .param("activeIngredient", "cet").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value(1));
        mvc.perform(get(path).param("name", "acetamol").param("category", "skincare").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"name=", "name=pa", "activeIngredient=x", "category=abc", "category=", "id=", "id=-1", "id=abc"})
    void rejectsInvalidSearchFilters(String filter) throws Exception {
        String[] pair = filter.split("=", 2);
        ResultActions result = mvc.perform(get("/products/search").param(pair[0], pair[1]).header(HEADER, 1));
        expectError(result, 400);
        result.andExpect(jsonPath("$.mensagem", org.hamcrest.Matchers.containsString(pair[0])));
    }

    @Test
    void listsCatalogAndReadsSingleProduct() throws Exception {
        mvc.perform(get("/products").header(HEADER, 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(100)))
                .andExpect(jsonPath("$[0].id").value(1)).andExpect(jsonPath("$[99].id").value(100));
        mvc.perform(get("/products/1").header(HEADER, 1)).andExpect(status().isOk())
                .andExpect(content().json("""
                        {"id":1,"name":"Paracetamol","description":"Medicamento genérico","price":12.90,
                         "category":"MEDICATION","activeIngredient":"Paracetamol","image":"paracetamol.png"}
                        """, org.springframework.test.json.JsonCompareMode.STRICT));
        expectError(mvc.perform(get("/products/999").header(HEADER, 1)), 404);
        expectError(mvc.perform(get("/products").header(HEADER, 999)), 404);
        expectError(mvc.perform(get("/products")), 400);
        expectError(mvc.perform(get("/products").header(HEADER, 0)), 400);
        expectError(mvc.perform(get("/products/abc").header(HEADER, 1)), 400);
    }

    @Test
    void registersAndLogsInWithPublicUserFields() throws Exception {
        String user = json(post("/register"), CREDENTIALS).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber()).andExpect(jsonPath("$.login").value("cliente"))
                .andExpect(jsonPath("$.*", hasSize(2))).andReturn().getResponse().getContentAsString();
        json(post("/login"), CREDENTIALS).andExpect(status().isOk()).andExpect(content().json(user));
        expectGenericError(json(post("/register"), CREDENTIALS));
        expectGenericError(json(post("/login"), "{\"login\":\"rodrigo\",\"password\":\"errada\"}"));
        expectGenericError(json(post("/login"), "{\"login\":\"ausente\",\"password\":\"senha\"}"));
        expectError(json(post("/login"), "{\"login\":\" \",\"password\":\"senha\"}"), 400);
        expectError(json(post("/register"), "{\"login\":\"usuario\"}"), 400);
    }

    private void expectGenericError(ResultActions response) throws Exception {
        expectError(response, 500);
        response.andExpect(jsonPath("$.mensagem").value("Erro interno do servidor."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "{}", "{\"productIds\":null}", "{\"productIds\":[null]}",
            "{\"productIds\":[0]}", "{\"productIds\":[-1]}"})
    void rejectsInvalidCartRequests(String body) throws Exception {
        expectError(json(post("/cart/").header(HEADER, 1), body), 400);
    }

    @Test
    void cartPreservesOrderOwnershipAndAtomicReplacement() throws Exception {
        json(post("/cart").header(HEADER, 1), "{\"productIds\":[1,2]}")
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.total").value(72.80));
        String items = "{\"productIds\":[1,1,3]}";
        String location = json(post("/cart/").header(HEADER, 1), items)
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.userId").value(1)).andExpect(jsonPath("$.total").value(41.70))
                .andReturn().getResponse().getHeader("Location");
        String other = json(post("/register"), "{\"login\":\"outro\",\"password\":\"senha\"}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long otherId = tools.jackson.databind.json.JsonMapper.builder().build().readTree(other).get("id").asLong();
        expectError(mvc.perform(get(location).header(HEADER, otherId)), 404);
        expectError(json(put(location).header(HEADER, otherId), items), 404);
        expectError(json(put(location).header(HEADER, 1), "{\"productIds\":[2,999]}"), 404);
        mvc.perform(get(location).header(HEADER, 1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.products", hasSize(3)))
                .andExpect(jsonPath("$.products[0].id").value(1))
                .andExpect(jsonPath("$.products[1].id").value(1))
                .andExpect(jsonPath("$.products[2].id").value(3))
                .andExpect(jsonPath("$.total").value(41.70));
        json(put(location).header(HEADER, 1), "{\"productIds\":[2]}").andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(59.90));
        json(put(location).header(HEADER, 1), "{\"productIds\":[]}").andExpect(status().isOk());
        mvc.perform(get(location).header(HEADER, 1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isEmpty()).andExpect(jsonPath("$.total").value(0));
    }
}
