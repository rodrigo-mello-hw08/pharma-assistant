package api.catalog.config;

import api.catalog.controller.response.CartResponse;
import api.catalog.controller.response.ProductResponse;
import api.catalog.exception.RegistroNaoEncontradoException;
import api.catalog.mapper.ProductMapper;
import api.catalog.service.CartService;
import api.catalog.service.ProductService;
import java.util.List;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogTools {
    @Bean
    ToolCallbackProvider catalogToolProvider(CartService carts, ProductService products, ProductMapper mapper) {
        return MethodToolCallbackProvider.builder().toolObjects(new ReadTools(carts, products, mapper)).build();
    }

    public record CartLookup(CartResponse cart) {}

    public record ReadTools(CartService carts, ProductService products, ProductMapper mapper) {
        @Tool(description = "Read a cart owned by the specified user.")
        public CartLookup readCart(long userId, long cartId) {
            try {
                return new CartLookup(carts.get(userId, cartId));
            } catch (RegistroNaoEncontradoException missing) {
                return new CartLookup(null);
            }
        }

        @Tool(description = "List available catalog products for the specified user.")
        public List<ProductResponse> listCatalog(long userId) {
            return products.list(userId).stream().map(mapper::toResponse).toList();
        }
    }
}
