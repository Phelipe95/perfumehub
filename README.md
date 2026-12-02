# PerfumeHub

Aplicação para gerenciar produtos, categorias, compras e estoque de uma pequena perfumaria.

Projeto de portfólio com **backend Java e frontend React**, desenvolvido a partir de uma necessidade real: ajudar no controle dos produtos disponíveis e dos custos de compra. Vendas e relatórios fazem parte da evolução planejada.

## Tecnologias

| Backend | Frontend | Infraestrutura e testes |
| --- | --- | --- |
| Java 21, Spring Boot 4 | React 19, TypeScript e Vite | PostgreSQL 17, Docker e Docker Compose |
| Spring Data JPA e Hibernate | React Router e CSS Modules | Flyway |
| Bean Validation | Fetch API, ESLint e Prettier | JUnit, Mockito, MockMvc e Testcontainers |
| springdoc-openapi (Swagger) e Actuator | | Vitest e Testing Library |
| | | GitHub Actions |

## Funcionalidades

**Backend**

- CRUD de produtos e categorias, com DTOs e validação de dados.
- Estoque sempre originado de compras: o produto nasce com estoque zero e só recebe unidades por entradas com custo.
- Cadastro de produto com compra inicial opcional.
- Compras com vários itens gravadas em uma única transação (`/entradas-estoque/lote`).
- Cálculo automático do custo médio ponderado e da margem (preço − custo médio).
- Histórico de compras por produto.
- Inativação e reativação de produtos com compras (que não podem ser excluídos).
- Busca de produtos por nome, categoria e situação.
- Nomes de categoria únicos sem diferenciar maiúsculas e minúsculas.
- Edição com controle de versão: uma alteração feita sobre dados desatualizados é recusada com 409.
- Respostas de erro padronizadas, inclusive para 405, 415 e 500, com mensagens por campo.
- Perfis `dev`, `prod` e `test`, CORS configurável por variável de ambiente e health check.

**Frontend**

- Navegação entre Estoque e Categorias, com página 404.
- Catálogo com busca sem acentos, filtro por categoria e situação e ordenação por nome, preço ou estoque.
- Cartões com custo médio, margem e alertas de "Sem estoque", "Estoque baixo" e "Inativo".
- Cadastro, edição, exclusão, inativação e reativação de produtos.
- Gestão de categorias: criação, edição, exclusão e quantidade de produtos por categoria.
- Registro de compras com vários itens: busca acessível (combobox com teclado), edição de itens, soma de itens repetidos e total da compra.
- Valores monetários aceitam vírgula e são calculados em centavos, sem erros de arredondamento.
- Notificações (toasts) de sucesso e erro, botão "Tentar novamente" e atualização do estoque sem recarregar a tela.
- Modais acessíveis, com bloqueio de fechamento durante salvamentos.

## Destaques técnicos

- **Transações:** produto e compra inicial, assim como os itens de uma compra, são gravados juntos; uma falha desfaz a operação.
- **Concorrência:** versionamento otimista com `@Version` impede que uma gravação desatualizada sobrescreva o estoque; o PUT exige a versão lida pelo cliente.
- **Histórico de custos:** cada entrada mantém seu custo; compras com preços diferentes não exigem duplicar produtos.
- **Consultas:** `open-in-view` desativado, `@EntityGraph`/`join fetch` para evitar N+1 e índices nas chaves estrangeiras.
- **Separação de responsabilidades:** backend organizado por domínio; frontend dividido em componentes, páginas, hooks, contextos, serviços HTTP e utilitários tipados.
- **Testes:** backend com testes unitários, de controller e de integração em PostgreSQL real (Testcontainers); frontend com testes de utilitários, cliente HTTP e componentes.

O custo médio considera o saldo existente e a nova entrada:

```text
(estoque atual × custo médio atual + quantidade comprada × custo unitário)
÷ (estoque atual + quantidade comprada)
```

O cálculo utiliza seis casas decimais. O preço de venda permanece independente do custo de compra.

## API

URL local: `http://localhost:8080`. Documentação interativa (perfil `dev`): `http://localhost:8080/swagger-ui.html`. Health check: `/actuator/health`.

| Recurso | Operações |
| --- | --- |
| `/produtos?nome=&categoriaId=&ativo=` | GET (filtros opcionais) e POST |
| `/produtos/{id}` | GET, PUT e DELETE |
| `/produtos/{id}/entradas` | GET — histórico de compras do produto |
| `/produtos/{id}/inativar` | PATCH |
| `/produtos/{id}/reativar` | PATCH |
| `/categorias` | GET e POST |
| `/categorias/{id}` | GET, PUT e DELETE |
| `/entradas-estoque` | POST — uma entrada |
| `/entradas-estoque/lote` | POST — compra com vários itens, em uma transação |

Cadastros retornam 201 e exclusões, 204. Produtos com compras não podem ser excluídos (409): inative-os. Produtos inativos não recebem novas compras. Valores monetários podem ser enviados como número ou texto (`"150.00"`); datas de compra não podem estar no futuro.

### Produto com compra inicial

`POST /produtos`:

```json
{
  "nome": "Malbec",
  "preco": "150.00",
  "categoriaId": 1,
  "compraInicial": {
    "dataCompra": "2026-11-21",
    "quantidade": 10,
    "custoUnitario": "100.00"
  }
}
```

O produto sempre começa com estoque zero; a compra inicial acrescenta a quantidade comprada. Para cadastrar sem compra, omita `compraInicial` ou envie `null`.

Resposta:

```json
{
  "id": 1,
  "nome": "Malbec",
  "preco": 150.00,
  "quantidadeEstoque": 10,
  "categoriaId": 1,
  "categoriaNome": "Amadeirados",
  "custoMedio": 100.00,
  "margem": 50.00,
  "ativo": true,
  "possuiCompras": true,
  "versao": 1
}
```

### Edição de produto

`PUT /produtos/{id}` recebe nome, preço, categoria e a `versao` lida anteriormente. Estoque e custo médio não são alterados por essa rota.

```json
{ "nome": "Malbec Gold", "preco": "169.90", "categoriaId": 1, "versao": 1 }
```

### Compra com vários itens

`POST /entradas-estoque/lote`:

```json
{
  "dataCompra": "2026-11-21",
  "itens": [
    { "produtoId": 1, "quantidade": 5, "custoUnitario": "98.50" },
    { "produtoId": 2, "quantidade": 2, "custoUnitario": "120.00" }
  ]
}
```

### Erros

Todas as respostas de erro seguem o mesmo formato. Em erros de validação, `campos` indica o campo de cada mensagem:

```json
{
  "erros": ["O nome do produto é obrigatório."],
  "campos": [{ "campo": "nome", "mensagem": "O nome do produto é obrigatório." }]
}
```

## Como executar

Pré-requisitos: **JDK 21, Docker e Node.js 22+ com npm**.

Copie `.env.example` para `.env` na raiz e defina `DB_PASSWORD`. Se o volume do banco já existir, use a senha original.

### Tudo com Docker

```powershell
docker compose --profile app up -d --build
```

Acesse `http://localhost:8081`. A API fica em `http://localhost:8080` (perfil `prod`, sem Swagger).

### Desenvolvimento

Banco e backend (PowerShell, na raiz):

```powershell
docker compose up -d
$env:DB_PASSWORD = "sua_senha_local"
.\mvnw.cmd spring-boot:run
```

O perfil `dev` é o padrão. O Flyway aplica as migrações automaticamente.

Frontend, em outro terminal:

```powershell
cd frontend
npm ci
npm run dev
```

Acesse `http://localhost:5173`. O proxy do Vite encaminha `/api` para `http://localhost:8080` (configurável por `API_PROXY_TARGET`; veja `frontend/.env.example`).

## Testes

Backend (na raiz; precisa apenas do Docker em execução — o Testcontainers sobe um PostgreSQL 17 temporário):

```powershell
.\mvnw.cmd test
```

Frontend (no diretório `frontend`):

```powershell
npm test            # Vitest
npm run typecheck
npm run lint
npm run format:check
npm run build
```

O GitHub Actions executa as duas suítes, o lint, a verificação de formatação e o build a cada push e pull request.

## Próximas etapas

- Registrar vendas para clientes identificados ou avulsos.
- Ajustes de estoque (perdas, avarias, inventário) e estoque mínimo por produto.
- Atributos de perfume (marca, volume, concentração).
- Compra como entidade própria, com fornecedor e histórico agrupado.
- Autenticação.
- Relatórios por período, com dashboard e exportação de planilha.

## Autor

**Phelipe Bessa** — [GitHub](https://github.com/Phelipe95)
