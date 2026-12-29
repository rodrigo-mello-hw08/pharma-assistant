package api.recommendation.service;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Component
public class CatalogClient {
    public record Product(long id, String name, String description, String category,
                          String activeIngredient, BigDecimal price, String image) {}
    record Cart(long id, long userId, List<Product> products, BigDecimal total) {}
    record Lookup(Cart cart) {}

    private final McpSyncClient client;
    private final ObjectMapper json;

    public CatalogClient(List<McpSyncClient> clients, ObjectMapper json) {
        this.client = clients.getFirst();
        this.json = json;
    }

    List<Product> cart(long userId, long cartId) {
        Lookup result = call("readCart", Map.of("userId", userId, "cartId", cartId), Lookup.class);
        if (result.cart() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return result.cart().products();
    }

    List<Product> products(long userId) {
        return List.of(call("listCatalog", Map.of("userId", userId), Product[].class));
    }

    private <T> T call(String name, Map<String, Object> arguments, Class<T> type) {
        try {
            var result = client.callTool(new McpSchema.CallToolRequest(name, arguments));
            if (!Boolean.TRUE.equals(result.isError()) && result.content().size() == 1
                    && result.content().getFirst() instanceof McpSchema.TextContent text) {
                return json.readValue(text.text(), type);
            }
            throw new IllegalStateException("Unexpected MCP response for " + name);
        } catch (RuntimeException failure) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha na consulta ao catálogo.", failure);
        }
    }
}
