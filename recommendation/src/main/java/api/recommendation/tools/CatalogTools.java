package api.recommendation.tools;

import api.recommendation.domain.CartLookup;
import api.recommendation.domain.Product;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class CatalogTools {
    private final McpToolClient client;

    public List<Product> readCart(long userId, long cartId) {
        CartLookup result = client.call("readCart", Map.of("userId", userId, "cartId", cartId), CartLookup.class);
        if (result.cart() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return result.cart().products();
    }

    public List<Product> listCatalog(long userId) {
        return List.of(client.call("listCatalog", Map.of("userId", userId), Product[].class));
    }
}
