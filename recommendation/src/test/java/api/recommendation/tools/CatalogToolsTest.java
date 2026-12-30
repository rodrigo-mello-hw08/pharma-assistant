package api.recommendation.tools;

import api.recommendation.domain.ProductCategory;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.*;

class CatalogToolsTest {
    private final McpSyncClient client = mock(McpSyncClient.class);
    private final CatalogTools catalog = new CatalogTools(new McpToolClient(List.of(client), JsonMapper.builder().build()));

    @Test
    void readsTypedProductCategory() {
        reply(new CallToolRequest("listCatalog", Map.of("userId", 1L)), """
                [{"id":6,"name":"Creme dental","category":"HYGIENE","price":8.90}]
                """);
        assertThat(catalog.listCatalog(1)).singleElement()
                .satisfies(product -> assertThat(product.category()).isEqualTo(ProductCategory.HYGIENE));
    }

    @Test
    void missingCartReturnsNotFound() {
        reply(new CallToolRequest("readCart", Map.of("userId", 1L, "cartId", 7L)), "{\"cart\":null}");
        assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(() -> catalog.readCart(1, 7))
                .satisfies(error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void malformedToolResponseReturnsBadGateway() {
        reply(new CallToolRequest("listCatalog", Map.of("userId", 1L)), "{");
        assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(() -> catalog.listCatalog(1))
                .satisfies(error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY));
    }

    private void reply(CallToolRequest request, String json) {
        CallToolResult result = mock(CallToolResult.class);
        when(result.content()).thenReturn(List.of(new TextContent(json)));
        when(client.callTool(request)).thenReturn(result);
    }
}
