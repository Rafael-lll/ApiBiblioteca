# Api-Biblioteca

API REST desenvolvida em **Java** com **Spring Boot**, **Spring Data JPA / Hibernate** e banco **H2**, para a disciplina de **Programação Orientada a Objetos (POO)**.

## Tecnologias e Arquitetura

- **Stack:** Java, Spring Boot, Spring Web, Spring Data JPA / Hibernate, H2 Database.
- **Camadas:** `model` (entidades e enums), `dal` (repositories), `bll` / `bll.impl` (interfaces e regras de negócio), `dto` e `controllers`.

## Requisitos Implementados (RF01 – RF13)

- **Usuários e Acesso:** Cadastro, login, atualização de perfil/endereço, histórico e controle de permissões (`CLIENTE`, `OPERADOR`, `ADMIN` via header `X-Usuario-Id`).
- **Catálogo e Acervo:** Cadastro de livros, controle individual de exemplares por código de patrimônio e busca por título, autor ou categoria.
- **Locações, Reservas e Devoluções:** Locação online/presencial, fila de espera para livros indisponíveis, renovação (bloqueada se houver reserva) e baixa automática na devolução.
- **Financeiro, Notificações e Relatórios:** Cálculo automático de taxa e multa diária (`R$ 2,50/dia`), alertas de eventos/prazos e relatórios gerenciais.

## Como Executar

1. Clone o repositório e importe no **STS** como *Existing Maven Projects* (ou execute `./mvnw spring-boot:run`).
2. A API sobe em `http://localhost:8080`.
3. **H2 Console:** `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:bibliotecadb` | `User`: `sa` | `Password`: vazio).

## Como Testar

- **Testador Automático (44 testes):** com a API rodando, execute na raiz:
  `node tester_biblioteca.mjs`
- **Postman:** importe o arquivo `ApiBibliotecaMR.postman_collection.json` localizado na raiz do repositório.
