# Api-Biblioteca

API REST desenvolvida em **Java 17 + Spring Boot + Spring Data JPA + H2** para o gerenciamento completo de uma biblioteca (usuários, catálogo, controle individual de exemplares físicos, locações, fila de reservas, renovações, multas por atraso, notificações automáticas e relatórios gerenciais), seguindo princípios de **Programação Orientada a Objetos (POO)** e arquitetura em camadas.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot** (Web MVC, Data JPA, Scheduling)
- **Hibernate** (ORM)
- **H2 Database** (banco relacional em memória com H2 Console)
- **Postman** e **Node.js** (testes automatizados de integração)

## Arquitetura de Pacotes

- `com.biblioteca.api.model` — Entidades JPA (`Usuario`, `Livro`, `Exemplar`, `Emprestimo`, `Reserva`, `Notificacao`)
- `com.biblioteca.api.model.enums` — Enums de domínio (`Perfil`, `StatusExemplar`, `StatusEmprestimo`, `StatusReserva`, `TipoRetirada`, `TipoNotificacao`)
- `com.biblioteca.api.dal` — Repositórios Spring Data JPA (`JpaRepository`)
- `com.biblioteca.api.bll` — Interfaces de serviço (`IUsuarioService`, `ILivroService`, `IEmprestimoService`, `IReservaService`, `INotificacaoService`, `IRelatorioService`, `ITokenService`)
- `com.biblioteca.api.bll.impl` — Implementações das regras de negócio (`@Service`, `@Transactional`, `@Scheduled`)
- `com.biblioteca.api.dto` — Objetos de transferência de dados (`LoginDTO`, `RespostaLoginDTO`, `ExemplarDTO`, `LocacaoDTO`, `ReservaDTO`, `RelatorioLivroDTO`)
- `com.biblioteca.api.controllers` — Endpoints REST (`/api/...`)

## Autenticação por Token (`X-Token`) e Permissões (RBAC)

A API utiliza autenticação por sessão baseada em **Token (UUID com expiração de 2 horas)** combinada com **RBAC** (`CLIENTE`, `OPERADOR` e `ADMIN`):

1. **Cadastro e Login**: crie uma conta em `POST /api/auth/register` e autentique-se em `POST /api/auth/login`. O login retorna um JSON contendo o campo `token`.
2. **Rotas Públicas** (não exigem `X-Token`):
   - `POST /api/auth/register`
   - `POST /api/auth/login`
   - `GET /api/livros`, `GET /api/livros/{id}`, `GET /api/livros/buscar` e `GET /api/livros/{id}/exemplares`
3. **Rotas Protegidas** (exigem o header `X-Token: <token>`):
   - Todas as rotas de `/api/usuarios/**`, `/api/emprestimos/**`, `/api/reservas/**`, `/api/notificacoes/**`, `/api/relatorios/**`, escrita em `/api/livros/**` e `POST /api/auth/logout`.
   - Requisições sem token, com token inválido ou expirado retornam **`401 Unauthorized`**.
   - Operações administrativas (cadastro de livros/exemplares, registro de devolução e relatórios gerenciais) exigem perfil `ADMIN` ou `OPERADOR` e retornam **`403 Forbidden`** para `CLIENTE`.
4. **Logout**: `POST /api/auth/logout` com o header `X-Token` invalida a sessão imediatamente.

## Requisitos Funcionais Atendidos (RF01 a RF13)

| RF | Funcionalidade | Principais Endpoints |
|---|---|---|
| **RF01** | Cadastro, Login com Token e Logout | `POST /api/auth/register`, `/login`, `/logout` |
| **RF02** | Gerenciamento de Perfil e Histórico | `GET/PUT /api/usuarios/{id}`, `GET /api/usuarios/{id}/historico` |
| **RF03** | Controle de Permissões (RBAC) | Validação via `X-Token` + Enum `Perfil` (`CLIENTE`, `OPERADOR`, `ADMIN`) |
| **RF04** | Cadastro Completo de Livros | `POST /api/livros`, `GET /api/livros` |
| **RF05** | Controle Individual de Exemplares | `POST/GET /api/livros/{id}/exemplares` |
| **RF06** | Busca e Filtros no Catálogo | `GET /api/livros/buscar?titulo=&autor=&categoria=` |
| **RF07** | Solicitação de Locação (Online, Envio, Presencial) | `POST /api/emprestimos` |
| **RF08** | Sistema de Reservas (Fila FIFO) | `POST /api/reservas`, `GET /api/reservas/livro/{id}` |
| **RF09** | Renovação de Empréstimo (bloqueada se houver fila) | `PATCH /api/emprestimos/{id}/renovar` |
| **RF10** | Devolução com Liberação Automática para Fila | `PATCH /api/emprestimos/{id}/devolver` |
| **RF11** | Cálculo de Taxa de Locação e Multa (`R$ 2,50/dia`) | Calculado automaticamente em `Emprestimo` |
| **RF12** | Notificações Automáticas (Eventos + `@Scheduled`) | `GET /api/notificacoes/usuario/{id}`, `PATCH /api/notificacoes/{id}/lida` |
| **RF13** | Relatórios Gerenciais | `GET /api/relatorios/{mais-alugados\|usuarios-ativos\|inadimplentes\|movimentacao}` |

## Como Executar o Projeto

1. Clone o repositório e importe como projeto Maven no **Spring Tool Suite (STS)** ou execute via terminal:
   ```bash
   mvn spring-boot:run
   ```
2. A API iniciará em `http://localhost:8080`.
3. **H2 Console**: acesse `http://localhost:8080/h2-console`
   - **JDBC URL**: `jdbc:h2:mem:bibliotecadb`
   - **User Name**: `sa`
   - **Password**: *(em branco)*

## Como Testar

### 1. Testador Automático (Node.js)
Com a API rodando na porta `8080`, execute na raiz do projeto:

```bash
node tester_biblioteca.mjs
```

O script executa **54 testes automatizados** cobrindo RF01 a RF13, autenticação via `X-Token`, bloqueios `401`/`403` e invalidação no logout.

### 2. Postman
1. Importe o arquivo `ApiBibliotecaMR_Token.postman_collection.json` no Postman.
2. Execute primeiro as requisições de cadastro e login na pasta **1. Auth e Usuarios**.
3. Os scripts de teste do Postman salvam automaticamente `{{tokenAdmin}}`, `{{tokenOperador}}` e `{{tokenCliente}}` nas variáveis da collection para uso nas demais pastas.
