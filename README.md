<div align="center">

# 🏀 Ticketfy API

**API REST para venda de ingressos de jogos da NBA, com assento numerado e reserva que expira.**

🚧 Em desenvolvimento: o módulo de **ginásios** está pronto, os próximos estão no [roadmap](#roadmap).

[Stack](#stack) · [Como rodar](#como-rodar) · [Rotas](#rotas) · [Erros](#erros) · [Testes](#testes) · [Roadmap](#roadmap)

</div>

## Sobre o projeto

O Ticketfy é um projeto de portfólio que simula a venda de ingressos da NBA. O objetivo é resolver os problemas reais desse tipo de sistema: impedir que o mesmo assento seja vendido duas vezes, segurar a reserva por tempo limitado e tratar o pagamento.

O que já funciona hoje:

- ✅ CRUD completo de ginásios
- ✅ Validação dos dados de entrada
- ✅ Nome de ginásio único, garantido no service e no banco
- ✅ Erros padronizados com `ProblemDetail`
- ✅ Banco versionado com migrations do Flyway
- ✅ Testes unitários do service

## Stack

<table align="center">
  <tr>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/java/java-original.svg" height="48" alt="Java 21"><br><sub><b>Java 21</b></sub></td>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/spring/spring-original.svg" height="48" alt="Spring Boot 4"><br><sub><b>Spring Boot 4</b></sub></td>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/hibernate/hibernate-original.svg" height="48" alt="Hibernate / JPA"><br><sub><b>Hibernate / JPA</b></sub></td>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/postgresql/postgresql-original.svg" height="48" alt="PostgreSQL 18"><br><sub><b>PostgreSQL 18</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/flyway/flyway-original.svg" height="48" alt="Flyway"><br><sub><b>Flyway</b></sub></td>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/docker/docker-original.svg" height="48" alt="Docker Compose"><br><sub><b>Docker Compose</b></sub></td>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/maven/maven-original.svg" height="48" alt="Maven"><br><sub><b>Maven</b></sub></td>
    <td align="center" width="140"><img src="https://raw.githubusercontent.com/devicons/devicon/v2.17.0/icons/junit/junit-original.svg" height="48" alt="JUnit"><br><sub><b>JUnit</b></sub></td>
  </tr>
</table>

O projeto também usa **Spring Data JPA**, **Bean Validation**, **Lombok**, **Mockito** e **Testcontainers**.

## Como rodar

Você precisa de **Java 21** e **Docker**. O Maven já vem com o projeto, pelo Maven Wrapper.

**1. Clone o repositório**

```bash
git clone https://github.com/rocharichard061/ticketfy-api.git
cd ticketfy-api
```

**2. Crie um arquivo `.env` na raiz do projeto**

```properties
DB_PASSWORD=escolha_uma_senha
```

O Docker Compose e a aplicação leem a senha desse arquivo. Ele está no `.gitignore` e não deve ser commitado.

**3. Suba o banco**

```bash
docker compose up -d
```

**4. Inicie a API**

```bash
./mvnw spring-boot:run
```

No Windows, use `.\mvnw.cmd spring-boot:run`.

A API fica disponível em `http://localhost:8080`, e o Flyway cria as tabelas na primeira execução.

## Rotas

| Método | Rota | O que faz | Sucesso | Erros |
| :-- | :-- | :-- | :-: | :-: |
| `POST` | `/ginasios` | Cadastra um ginásio | `201` | `400` `409` |
| `GET` | `/ginasios` | Lista todos os ginásios | `200` | |
| `GET` | `/ginasios/{id}` | Busca um ginásio pelo id | `200` | `404` |
| `PUT` | `/ginasios/{id}` | Atualiza nome e cidade | `200` | `400` `404` `409` |
| `DELETE` | `/ginasios/{id}` | Remove um ginásio | `204` | `404` |

`nome` e `cidade` são obrigatórios e aceitam até 100 caracteres.

**Exemplo**

```http
POST /ginasios
Content-Type: application/json

{
  "nome": "Chase Center",
  "cidade": "San Francisco"
}
```

```http
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 1,
  "nome": "Chase Center",
  "cidade": "San Francisco"
}
```

## Erros

Os erros tratados pela API seguem o formato `application/problem+json` ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)), montado em um único lugar, o `GlobalExceptionHandler`.

| Status | Quando acontece |
| :-: | :-- |
| `400` | Um ou mais campos são inválidos |
| `404` | O ginásio não existe |
| `409` | Já existe um ginásio com esse nome |

Exemplo de busca por um id que não existe:

```json
{
  "title": "Ginásio não Encontrado",
  "status": 404,
  "detail": "Ginásio não encontrado com o id 999"
}
```

Nos erros de validação, a resposta traz também a lista `erros`, com o problema de cada campo.

## Testes

```bash
./mvnw test
```

| Classe | O que cobre | Testes |
| :-- | :-- | :-: |
| `GinasioServiceTest` | Regras do service, com o repositório simulado pelo Mockito | 10 |
| `TicketfyApiApplicationTests` | Subida da aplicação com um PostgreSQL real, via Testcontainers | 1 |

O Docker precisa estar aberto para o segundo teste. Para rodar só os testes unitários, sem Docker:

```bash
./mvnw test -Dtest=GinasioServiceTest
```

## Estrutura

O código é organizado por funcionalidade: tudo que é de ginásio fica no pacote `ginasio`.

```text
src/main
├── java/com/ticketfy
│   ├── exceptions
│   │   └── GlobalExceptionHandler     # transforma exceções em ProblemDetail
│   └── ginasio
│       ├── dto                        # dados de entrada e saída
│       ├── exceptions                 # erros de negócio do ginásio
│       ├── Ginasio                    # entidade
│       ├── GinasioController          # rotas HTTP
│       ├── GinasioRepository          # acesso ao banco
│       └── GinasioService             # regras de negócio
└── resources
    ├── application.yaml
    └── db/migration                   # migrations do Flyway
```

## Roadmap

- [x] **Ginásio:** CRUD, validação, erros e testes unitários
- [ ] **Assento:** setor, fileira e número, sem repetição no mesmo ginásio
- [ ] **Partida:** times, data e ginásio
- [ ] **Ingresso:** um por assento em cada partida, com preço e status
- [ ] **Usuário:** email único e senha guardada só como hash
- [ ] **Pedido:** reserva de 10 minutos, tudo ou nada, com chave de idempotência
- [ ] **Pagamento:** simulado, com nova tentativa dentro do prazo da reserva
- [ ] **Acesso (v2):** login e perfis de cliente e administrador

<details>
<summary><b>Ver a modelagem planejada do banco</b></summary>

<br>

Hoje só a tabela `ginasio` existe. As outras são o plano do projeto.

```mermaid
erDiagram
    GINASIO ||--o{ ASSENTO : possui
    GINASIO ||--o{ PARTIDA : recebe
    PARTIDA ||--o{ INGRESSO : oferece
    ASSENTO ||--o{ INGRESSO : gera
    INGRESSO ||--o{ ITEM_PEDIDO : aparece_em
    PEDIDO ||--|{ ITEM_PEDIDO : contem
    USUARIO ||--o{ PEDIDO : faz
    PEDIDO ||--o{ PAGAMENTO : recebe
```

</details>

## Autor

Feito por **Richard** · [@rocharichard061](https://github.com/rocharichard061)
