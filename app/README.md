# Pharma Assistente

Interface em React para cadastro, login e consulta de produtos.

## Executar localmente

Inicie o serviço `catalog` na porta 8080. Na pasta `app`, execute:

```sh
npm ci
npm run dev
```

Abra o endereço exibido pelo Vite. O catálogo fica em `/`, o login em `/login` e o cadastro em `/register`.

## APIs

| Prefixo usado pelo frontend | Destino local |
| --- | --- |
| `/api/catalog` | `http://localhost:8080` |
| `/api/recommendation` | `http://localhost:9090` |

Os destinos ficam em `vite.config.js`. O proxy remove o prefixo antes de encaminhar a requisição. As telas atuais usam apenas o catálogo. Em produção, configure esses encaminhamentos no servidor da aplicação e sirva `index.html` para as rotas do React Router.

## Imagens de produtos

Coloque o arquivo em `src/assets/medicamentos/` e informe seu nome exato no campo `image` do produto, por exemplo `ibuprofeno.png`. O Vite inclui os arquivos no build. Produtos com nome ausente ou desconhecido são exibidos sem foto.

## Verificação

Execute `npm run lint` e `npm run build`. Para conferir o resultado localmente, execute `npm run preview`.
