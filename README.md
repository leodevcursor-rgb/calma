# Baralho da Calma

Trilha CALMA no mesmo padrão das demais: Postgres, API Spring Boot, nginx e deploy na Hostinger.

- **web** — nginx na porta do host `8094`, proxy de `/api/`
- **api** — login, termos e estado do baralho (`GET/PUT /api/v1/me/state`)
- **postgres** — volume `calma-pgdata`, só na rede interna

A tela de login fica na raiz. Favoritos, histórico, preferências e o registro da sessão sobem para a conta depois do aceite dos termos.

Produção (depois do DNS `calma` → VPS): https://calma.trilhasclinicas.com.br

Local:

```
docker compose up -d --build
```

Abra http://localhost:8094
