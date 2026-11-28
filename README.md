# PerfumeHub

Aplicação para gerenciar produtos, categorias, compras e estoque de uma pequena perfumaria.

Projeto de portfólio com **backend Java e frontend React**, desenvolvido a partir de uma necessidade real: ajudar no controle dos produtos disponíveis e dos custos de compra. Vendas e relatórios fazem parte da evolução planejada.

## Tecnologias

| Backend | Frontend | Infraestrutura e testes |
| --- | --- | --- |
| Java 21, Spring Boot 4 | React, JavaScript e Vite | PostgreSQL 17 e Docker Compose |
| Spring Data JPA e Hibernate | CSS Modules | Flyway |
| Bean Validation | Fetch API e ESLint | JUnit, Mockito e MockMvc |

## Funcionalidades

**Backend**

- CRUD de produtos e categorias, com DTOs e validação de dados.
- Cadastro de produto com compra inicial opcional.
- Entradas de estoque com data, quantidade e custo unitário.
- Cálculo automático do custo médio ponderado.
- Edição dos dados do produto preservando estoque e custo médio.
- Bloqueio da exclusão de produtos com compras e categorias com produtos vinculados.
- Respostas padronizadas para erros 400, 404 e conflitos 409.

**Frontend**

- Catálogo integrado à API, com busca e filtro por categoria.
- Cadastro de produtos e categorias com atualização imediata da interface.
- Compra inicial integrada ao cadastro do produto.
- Skeleton Screen no carregamento do catálogo.
- Modais com limpeza dos campos e bloqueio de fechamento durante salvamentos.
- Interface para montar compras com vários itens, incluindo busca com sugestões, quantidade, subtotal e remoção.

> O envio da compra com vários itens ainda está em desenvolvimento. Edição e exclusão pela interface, vendas, relatórios e navegação entre as demais telas também estão pendentes.

## Destaques técnicos

- **Transações:** produto e compra inicial são gravados juntos; uma falha desfaz a operação.
- **Concorrência:** versionamento otimista com `@Version` impede que uma gravação desatualizada sobrescreva o estoque.
- **Histórico de custos:** cada entrada mantém seu custo; compras com preços diferentes não exigem duplicar produtos.
- **Separação de responsabilidades:** backend organizado por domínio; frontend dividido em componentes, hooks, serviços HTTP e utilitários.
- **121 testes de backend aprovados** na última execução completa, incluindo persistência, validação, rollback e conflito entre compras concorrentes.

O custo médio considera o saldo existente e a nova entrada:

```text
(estoque atual × custo médio atual + quantidade comprada × custo unitário)
÷ (estoque atual + quantidade comprada)
```

O cálculo utiliza seis casas decimais. O preço de venda permanece independente do custo de compra.

## API

URL local: `http://localhost:8080`.

| Recurso | Operações |
| --- | --- |
| `/produtos` | GET e POST |
| `/produtos/{id}` | GET, PUT e DELETE |
| `/categorias` | GET e POST |
| `/categorias/{id}` | GET, PUT e DELETE |
| `/entradas-estoque` | POST — uma entrada por requisição |

O PUT de produtos recebe somente nome, preço e categoria. As exclusões retornam 204; os cadastros retornam 201.

### Produto com compra inicial

`POST /produtos`, com `Content-Type: application/json`:

```json
{
  "nome": "Malbec",
  "preco": 150.00,
  "quantidadeEstoque": 0,
  "categoriaId": 1,
  "compraInicial": {
    "dataCompra": "2026-11-21",
    "quantidade": 10,
    "custoUnitario": 100.00
  }
}
```

A categoria deve existir. Com compra inicial, o estoque informado deve ser zero; a entrada acrescenta a quantidade comprada. Para cadastrar sem compra, omita `compraInicial` ou envie `null`.

Exemplo de erro padronizado:

```json
{
  "erros": ["Já existe uma categoria com esse nome."]
}
```

## Como executar

Pré-requisitos: **JDK 21, Docker e Node.js com npm**. O ambiente de desenvolvimento utiliza Node.js 24 e npm 11.

Os comandos abaixo usam PowerShell.

### Backend

```powershell
git clone https://github.com/Phelipe95/perfumehub.git
cd perfumehub
$env:DB_PASSWORD = "sua_senha_local"
docker compose up -d
.\mvnw.cmd spring-boot:run
```

Aguarde o PostgreSQL ficar disponível antes de iniciar a aplicação. O Flyway aplica as migrações automaticamente.

Use a senha original se o volume do banco já estiver inicializado. Defina `DB_PASSWORD` na mesma sessão que executará o backend.

### Frontend

Em outro terminal, na raiz do projeto:

```powershell
cd frontend
npm ci
npm run dev
```

Acesse `http://localhost:5173`. O proxy do Vite encaminha `/api` para o backend em `http://localhost:8080` durante o desenvolvimento.

## Testes

Com o PostgreSQL em execução, crie o banco de testes **uma única vez**:

```powershell
docker compose exec postgres createdb -U perfumehub perfumehub_test
```

Na raiz, com `DB_PASSWORD` definida:

```powershell
.\mvnw.cmd test
```

Os testes de integração usam o perfil `test` e o banco `perfumehub_test`.

No diretório `frontend`:

```powershell
npm run lint
npm run build
```

Ainda não há uma suíte automatizada de testes do frontend.

## Próximas etapas

- Gravar compras com vários itens em uma única transação e integrar o envio pela interface.
- Integrar edição e exclusão de produtos e navegação entre páginas.
- Registrar vendas para clientes identificados ou avulsos.
- Criar relatórios por período, com dashboard e exportação de planilha.
- Documentar a API com OpenAPI/Swagger e adicionar testes do frontend.

## Autor

**Phelipe Bessa** — [GitHub](https://github.com/Phelipe95)

