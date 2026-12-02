# Finanças

App pessoal em Spring Boot para registrar gastos com o mínimo de esforço e ver o relatório do mês no browser.

## Requisitos

- Java 17+
- Maven 3.9+

## Rodar localmente

```bash
export APP_ACCESS_TOKEN=dev-token
./mvnw spring-boot:run
```

Se não houver wrapper Maven:

```bash
mvn spring-boot:run
```

Abra:

- `http://localhost:8080/?k=dev-token` — primeira visita (grava cookie HttpOnly)
- `http://localhost:8080/` — registrar gasto
- `http://localhost:8080/?v=45.90&d=mercado` — atalho de registro
- `http://localhost:8080/mes` — mês atual
- `http://localhost:8080/mes/2026-03` — mês específico

No formulário, use um campo só, por exemplo: `45,90 mercado`.

## Variáveis de ambiente

| Variável | Padrão (local) | Descrição |
|---|---|---|
| `APP_ACCESS_TOKEN` | `dev-token` | Token de acesso (query `?k=` na 1ª visita) |
| `PORT` | `8080` | Porta HTTP |
| `DATABASE_URL` | H2 arquivo `./data/financas` | JDBC URL |
| `DATABASE_USERNAME` | `sa` | Usuário do banco |
| `DATABASE_PASSWORD` | (vazio) | Senha do banco |
| `DATABASE_DRIVER` | `org.h2.Driver` | Driver JDBC |
| `SPRING_PROFILES_ACTIVE` | — | Use `postgres` em produção |

### Postgres (produção)

```bash
export SPRING_PROFILES_ACTIVE=postgres
export DATABASE_URL=jdbc:postgresql://HOST:5432/financas
export DATABASE_USERNAME=...
export DATABASE_PASSWORD=...
export APP_ACCESS_TOKEN=seu-token-secreto
```

## Testes

```bash
mvn -q test
```

## Deploy

Spring Boot **não** roda na Vercel (runtime Node/serverless). Hospede em:

- [Railway](https://railway.app/)
- [Render](https://render.com/)
- [Fly.io](https://fly.io/)

Use Postgres gerenciado nesses provedores. Opcionalmente, uma página estática na Vercel pode só redirecionar para o app.

Timezone do app: `America/Sao_Paulo`.
