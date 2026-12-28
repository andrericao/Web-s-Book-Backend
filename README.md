# Web's Book: back-end

API do Web's Book (Java 21, Spring Boot 3.5, PostgreSQL). O contrato e as regras de branch ficam na
[documentação](https://github.com/andrericao/Web-s-Book-Docs).

## Rodar

Requer Java 21 e Docker.

```sh
cp .env.example .env    # preencha DB_URL (jdbc:postgresql://localhost:5432/websbook), DB_USER (websbook) e DB_PASSWORD; porta 5432 ocupada? mude DB_PORT e a porta em DB_URL
docker compose up -d
./mvnw spring-boot:run
```

- API: `http://localhost:8080/v1`
- Health: `/v1/actuator/health`
- Swagger: `/v1/swagger-ui.html`

Leitura sem login: `/v1/partes`, `/v1/partes/{tema}/capitulos`, `/v1/experiencias` e `/v1/experiencias/{id}`.
O banco já vem com experiências de exemplo (coluna `exemplo`, título começando com "Exemplo:").

## Testar

```sh
./mvnw verify    # JUnit, ArchUnit e cobertura mínima de 80%; precisa do Docker (Testcontainers)
npx newman@6 run postman/websbook.postman_collection.json    # com a API no ar
```

## Publicar (Docker)

A imagem vem do `Dockerfile`. Variáveis:

- Banco: `DATABASE_URL` no formato do Render (`postgresql://usuario:senha@host/banco`), ou `DB_URL`
  (esse formato ou `jdbc:postgresql://host:5432/banco`), `DB_USER` e `DB_PASSWORD`. Se vierem as duas, vale `DB_URL`.
- `CORS_ALLOWED_ORIGINS` e `SERVER_PORT` (sem ela vale `PORT`, depois 8080).

Verificação de saúde: `/v1/actuator/health`.

## Licença

[AGPL-3.0](LICENSE) com termo de atribuição ([NOTICE](NOTICE)).
