package api.recommendation.tools;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Component
public class McpToolClient {
    private final McpSyncClient client;
    private final ObjectMapper json;

    public McpToolClient(List<McpSyncClient> clients, ObjectMapper json) {
        this.client = clients.getFirst();
        this.json = json;
    }

    <T> T call(String name, Map<String, Object> arguments, Class<T> type) {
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
