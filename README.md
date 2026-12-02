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
| `PORT` | `8080` | Porta HTTP (Railway define automaticamente) |
| `DATABASE_URL` | H2 arquivo `./data/financas` | JDBC URL (perfil `postgres`) |
| `DATABASE_USERNAME` | `sa` | Usuário do banco (perfil `postgres`) |
| `DATABASE_PASSWORD` | (vazio) | Senha do banco (perfil `postgres`) |
| `DATABASE_DRIVER` | `org.h2.Driver` | Driver JDBC |
| `SPRING_PROFILES_ACTIVE` | — | Use `prod` no Railway |
| `PGHOST` / `PGPORT` / `PGDATABASE` / `PGUSER` / `PGPASSWORD` | — | Injetadas pelo plugin Postgres no Railway (perfil `prod`) |

### Postgres (produção manual)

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

## Deploy no Railway

Spring Boot **não** roda na Vercel. Use Railway com Postgres.

### Arquivos de deploy neste repo

- `Dockerfile` — build multi-stage (Maven + JRE 17)
- `railway.toml` — builder Docker, healthcheck em `/health`
- perfil Spring `prod` — Postgres via `PG*`, cookie Secure, forward headers

### Passo a passo (dashboard)

1. Abra [railway.app](https://railway.app/) e faça login.
2. **New Project** → **Deploy from GitHub repo** → selecione `Wanderson027/Financas`.
3. Escolha o branch com o app (`cursor/mvp-controle-mensal-ff9a` até o merge, depois `master`).
4. No serviço gerado, confirme que o build usa o `Dockerfile` (ou deixe o `railway.toml` aplicar).
5. **Add Plugin / Database** → **PostgreSQL**. Depois **Connect** / reference a variável do Postgres no serviço da app (Railway injeta `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`).
6. Em **Variables** do serviço da app, defina:
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - `APP_ACCESS_TOKEN` = um token forte que **você** gera (não use o valor de exemplo abaixo)
7. **Deploy**. Em **Settings → Networking → Generate Domain**, anote a URL pública.
8. Primeiro acesso: `https://SEU-DOMINIO.up.railway.app/?k=SEU_TOKEN`.

`PORT` é definido pelo Railway; o app já lê `${PORT:8080}`. Não é necessário comando de start customizado além do `ENTRYPOINT` do Dockerfile (`java -jar app.jar`).

### Variáveis obrigatórias no Railway

| Variável | Quem define | Valor |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | você | `prod` |
| `APP_ACCESS_TOKEN` | você | token secreto (veja formato abaixo) |
| `PORT` | Railway | automático |
| `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD` | plugin Postgres | automático ao vincular o banco |

### Formato sugerido para `APP_ACCESS_TOKEN`

Gere localmente e cole só no painel do Railway (não commitar):

```bash
openssl rand -hex 24
```

Exemplo de formato (não use este valor): `financas_<saída-do-openssl>`, por exemplo `financas_a1b2c3...`.

### CLI (opcional)

Se tiver o Railway CLI autenticado:

```bash
railway login
railway init
railway add --database postgres
railway variables set SPRING_PROFILES_ACTIVE=prod
railway variables set APP_ACCESS_TOKEN="$(openssl rand -hex 24)"
railway up
railway domain
```

Timezone do app: `America/Sao_Paulo`.
