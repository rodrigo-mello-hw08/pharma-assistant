# Pharma Assistant

O Pharma Assistant é uma prova de conceito (POC) de um e-commerce fictício de produtos farmacêuticos. O objetivo é usar os itens do carrinho para sugerir produtos complementares que o usuário possa encontrar e adicionar à compra. O catálogo determina quais produtos podem ser sugeridos. A base de conhecimento ajuda a explicar por que uma sugestão é pertinente.

## Módulos

| Pasta | Responsabilidade |
| --- | --- |
| [app](app/) | Interface em React e Vite para criar conta, entrar, buscar produtos, montar o carrinho e pedir sugestões. O [guia do frontend](app/README.md) descreve como executar a aplicação localmente. |
| [catalog](catalog/) | Serviço Spring Boot responsável por usuários, produtos e carrinhos. Mantém os dados em H2 e tem o papel de servidor MCP (*Model Context Protocol*) na arquitetura de recomendações. Consulte os [contratos HTTP e convenções do catálogo](catalog/README.md). |
| [recommendation](recommendation/) | Serviço Spring AI que integra a LLM da OpenAI, um cliente MCP e a recuperação de conhecimento (RAG). Os [documentos de produtos e medicações](recommendation/src/main/resources/rag/) fornecem contexto para as sugestões. |

No desenvolvimento local, o frontend encaminha `/api/catalog` à porta `8080` e `/api/recommendation` à porta `8082`. O proxy remove o prefixo antes de encaminhar cada chamada. [Configuração do Vite](app/vite.config.js)

## Fluxo previsto ao clicar em Sugerir

```mermaid
sequenceDiagram
    actor U as Usuário
    participant A as Frontend
    participant R as Recommendation
    participant C as Catalog
    participant K as Base de conhecimento
    participant L as LLM da OpenAI

    U->>A: Solicita uma sugestão no carrinho
    A->>R: Envia a solicitação com o contexto do carrinho
    R->>C: Consulta produtos por ferramentas MCP
    C-->>R: Retorna produtos cadastrados
    R->>K: Recupera informações relevantes para os itens
    K-->>R: Retorna trechos sobre produtos e medicações
    R->>L: Fornece o contexto recuperado e os produtos do catálogo
    L-->>R: Propõe sugestões de produtos complementares
    R-->>A: Retorna sugestões restritas aos produtos do catálogo
    A-->>U: Exibe as sugestões no painel do carrinho
```

## Estado atual da POC

- **Compra.** O usuário já pode criar conta, entrar, buscar produtos, adicioná-los ao carrinho e consultar o total. A API permite remover itens enviando a lista atualizada em `PUT /cart/{id}`. O controle de remoção na interface é uma próxima etapa.
- **Sugestões na interface.** O botão **Sugerir** sorteia uma de três mensagens locais e a exibe abaixo dos itens. A integração desse botão com o serviço de recomendações está prevista no fluxo acima.
- **RAG e MCP.** O serviço de recomendações já define `GET /rag?question=...` para responder a uma pergunta com contexto recuperado da base. O projeto inclui as dependências de cliente e servidor MCP. A consulta ao catálogo por ferramentas MCP como parte de uma sugestão de carrinho ainda precisa ser integrada de ponta a ponta. [Controller do RAG](recommendation/src/main/java/api/recommendation/controller/RagController.java)

## Guia para os próximos prompts

Indique o módulo a alterar, o comportamento desejado, o contrato existente e um resultado observável para validar a entrega. Use português na interface e inglês nos nomes de arquivos, pastas e identificadores. Para alterações no fluxo de recomendação, explicite quais dados vêm do catálogo e qual contexto deve ser recuperado pelo RAG.

**Exemplo de prompt**

> Altere somente `app/` para permitir remover uma unidade de um produto no painel do carrinho. Reutilize o contrato `PUT /cart/{id}` documentado em `catalog/README.md`, com o cabeçalho `X-User-Id` e a lista completa de IDs restantes. Ao remover uma de duas unidades iguais, o painel deve mostrar uma unidade e o total devolvido pela API. Execute lint e build. Eu farei o teste no navegador.
