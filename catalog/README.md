# Pharma Assistant — Catalog

O `catalog` é o serviço de catálogo da prova de conceito (POC) do Pharma Assistant. Ao solicitar ou implementar uma alteração com auxílio de IA, use as convenções abaixo para definir onde cada classe deve ficar, como representar os dados da API e quais arquivos SQL revisar.

## Tecnologias

O projeto usa Java 25 e Spring Boot **4.2.1**, com Spring Web MVC para a API HTTP, Spring Data JPA para persistência e H2 como banco de dados. Para o servidor MCP (Model Context Protocol), o projeto inclui o starter `spring-ai-starter-mcp-server-webmvc` do Spring AI **2.1.1**. As versões estão declaradas no [pom.xml](pom.xml).

## Organização do código

Os pacotes abaixo são relativos a `api.catalog`, em `src/main/java/api/catalog/`.

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Declarar os controllers HTTP e delegar a execução dos casos de uso aos serviços. |
| `controller.request` | Definir os dados de entrada de cada operação em uma classe ou record. |
| `controller.response` | Definir os dados de saída de cada operação em uma classe ou record. |
| `domain` | Declarar as entidades de domínio e mapear sua persistência com anotações JPA, como `@Entity` e `@Id`. |
| `service` | Implementar os casos de uso e suas regras de negócio. |
| `mapper` | Converter dados entre entidades e objetos de entrada ou saída. Manter toda regra de negócio fora dos mappers. |
| `repository` | Declarar os repositórios responsáveis pelo acesso aos dados. |
| `config` | Concentrar as classes de configuração do serviço. |
| `validator` | Declarar as classes de validação. |

## Contratos da API

Sempre declare classes ou records próprios para os dados de entrada e saída. Para uma operação de carrinho, o [NewCartRequest](src/main/java/api/catalog/controller/request/NewCartRequest.java) exemplifica uma entrada com uma lista de IDs de produtos. Para devolver produtos, o [ProductResponse](src/main/java/api/catalog/controller/response/ProductResponse.java) exemplifica uma saída com ID, nome, descrição e preço.

Use um mapper para converter cada DTO de entrada em objeto de domínio e cada objeto de domínio em DTO de saída. Essa regra também vale para os produtos dentro de um carrinho. Os serviços consultam o banco, verificam o proprietário e calculam o total.

Valide os DTOs com `spring-boot-starter-validation` e receba os corpos JSON com `@Valid`. Login e senha exigem `@NotBlank` e até 255 caracteres. A lista `productIds` exige `@NotNull` e cada ID precisa ser preenchido e positivo. Use restrições como `@DecimalMin` quando o contrato receber um valor decimal.

| Método e rota | Entrada | Resposta |
| --- | --- | --- |
| `POST /register` | JSON com `login` e `password` | `201` com `id` e `login` |
| `POST /login` | JSON com `login` e `password` | `200` com `id` e `login` |
| `GET /products` | Header `X-User-Id` | `200` com produtos ordenados por ID |
| `GET /products/{id}` | Header `X-User-Id` | `200` com o produto |
| `GET /products/search` | Header `X-User-Id` e filtros opcionais `name`, `id`, `category` e `activeIngredient` | `200` com os produtos que atendem a todos os filtros, ordenados por ID. Sem filtros, lista todo o catálogo. |
| `POST /cart` ou `POST /cart/` | Header `X-User-Id` e JSON com `productIds` | `201` com o carrinho e sua URL no header `Location` |
| `GET /cart/{id}` | Header `X-User-Id` | `200` com o carrinho do proprietário |
| `PUT /cart/{id}` | Header `X-User-Id` e JSON com `productIds` | `200` com o carrinho atualizado |

Por exemplo, envie `{"login":"rodrigo","password":"12345678"}` a `POST /login`. Use o ID retornado no header `X-User-Id: 1` e envie `{"productIds":[1,1,3]}` a `POST /cart/`. A resposta traz `id`, `userId`, `products` na ordem enviada e `total` de 41.70 com a carga inicial. Cada produto inclui `id`, `name`, `description`, `price`, `category`, `activeIngredient` e `image`.

Para substituir todos os itens, envie `{"productIds":[2]}` por `PUT` à URL devolvida em `Location`, com o mesmo header de usuário. Enviar `{"productIds":[]}` esvazia o carrinho. Uma alteração rejeitada preserva os itens anteriores.

O handler global do pacote `exception` retorna erros no formato `{"status":404,"mensagem":"Carrinho não encontrado."}`. Entradas inválidas geram `400`. Recursos ausentes e carrinhos de outro usuário geram `404`. Credenciais incorretas, cadastro duplicado e falhas inesperadas usam o erro genérico `500` com a mensagem `Erro interno do servidor.`.

### Busca de produtos

Use, por exemplo, `GET /products/search?name=Para&id=1&id=2&category=medication&activeIngredient=cet`. Repita `id` para selecionar qualquer um dos IDs positivos informados. Nome e princípio ativo aceitam trechos de pelo menos três caracteres após remover espaços nas extremidades. A categoria aceita um valor completo de `MEDICATION`, `SKINCARE` ou `HYGIENE`. Os filtros de texto ignoram maiúsculas e minúsculas. Filtros vazios ou inválidos retornam `400`. Uma busca válida sem resultados retorna `[]`.

## Banco de dados

- Defina a estrutura das tabelas em [schema.sql](src/main/resources/db/schema.sql). Ao alterar uma entidade persistida, confira se o mapeamento JPA corresponde às tabelas e colunas desse script.
- Mantenha a carga inicial em [data.sql](src/main/resources/db/data.sql). Ao alterar o esquema, revise os dados iniciais para que continuem compatíveis.

## Limitações da POC

- A POC prevê o armazenamento de senhas em texto puro.
- Os endpoints de produtos e carrinhos confiam no ID informado pelo cliente em `X-User-Id`. O login devolve o ID para uso nesse header. A POC não emite tokens de autenticação.
