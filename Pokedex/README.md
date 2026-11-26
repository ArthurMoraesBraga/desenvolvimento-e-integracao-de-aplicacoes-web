# Pokédex — Full Stack

Aplicação full stack da Pokédex de Kanto.

```
Pokedex/
├─ frontend/            # React + Vite (Atividade 03)
├─ backend/             # API Spring Boot + MongoDB
├─ Script_Pokedex.sql   # script de dados (origem do seed)
└─ README.md            # este arquivo (esqueleto)
```

## Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev     # http://localhost:5173
npm run build
```

Detalhes em `frontend/README.md`.

## Backend (Spring Boot + MongoDB)

- Java 25, Spring Boot 4.x, MongoDB.
- `groupId` `com.example`, `artifactId` `pokedex-api`, pacote base `com.example.pokedex`.

```bash
cd backend
./mvnw spring-boot:run
```

Configure a conexão com o MongoDB pela variável `MONGODB_URI` (veja
`backend/.env.example`). Sem ela, usa `mongodb://localhost:27017/pokedex`.

Na primeira execução, se a coleção `pokemons` estiver vazia, o seeder lê o
`Script_Pokedex.sql` e popula as coleções `pokemons`, `types` e `trainers`.

> TODO: completar este README (endpoints da API, deploy, etc.).
