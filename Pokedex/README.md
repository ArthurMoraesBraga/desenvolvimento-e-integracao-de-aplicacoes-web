# Pokédex — Full Stack

Pokédex de Kanto com frontend em React + Vite e uma API REST em Spring Boot
que guarda os dados no MongoDB. Os dados vêm do `Script_Pokedex.sql`, que é
convertido em documentos na primeira execução do backend.

Funcionalidades:

- listagem dos 151 Pokémon com busca por nome/número, filtro por tipo e botão
  Aleatório;
- modal de detalhes com barras de atributos e Pokémon relacionados;
- cadastro, edição e exclusão de Pokémon pela interface;
- página de treinadores com os times vindos da API;
- favoritos salvos no Supabase.

## Integrantes

- Arthur Moraes
- Gabriel Hermont

## Arquitetura

```
Script_Pokedex.sql ──(seed na 1ª execução)──> MongoDB (Atlas)
                                                 │
                                        Spring Boot (API REST, :8080)
                                                 │  JSON via fetch
                                        React + Vite (:5173)
```

1. **Script_Pokedex.sql**: script relacional original, com as tabelas
   `Pokemon`, `Types`, `Rel_Pokemon_Type`, `Trainers` e `Rel_Trainer_Pokemon`.
2. **MongoDB**: o backend lê o script (`backend/src/main/resources/data/`) e
   cria as coleções `pokemons`, `types` e `trainers`.
3. **Spring Boot**: expõe a API REST em `http://localhost:8080/api`.
4. **React + Vite**: consome a API pelo módulo `frontend/src/services/api.js`.
   Os favoritos continuam no Supabase.

### Estrutura de pastas

```
Pokedex/
├─ Script_Pokedex.sql              # script de dados original
├─ README.md                       # este arquivo
├─ backend/                        # API Spring Boot + MongoDB
│  ├─ pom.xml
│  ├─ mvnw / mvnw.cmd              # Maven Wrapper (não precisa instalar o Maven)
│  ├─ requests.http                # exemplos de todas as rotas
│  ├─ .env.example                 # modelo da variável MONGODB_URI
│  └─ src/main/
│     ├─ java/com/example/pokedex/
│     │  ├─ PokedexApiApplication.java
│     │  ├─ config/                # CorsConfig (libera o frontend)
│     │  ├─ controller/            # PokemonController, TypeController, TrainerController
│     │  ├─ exception/             # ApiError + GlobalExceptionHandler
│     │  ├─ model/                 # Pokemon, Stats, TypeRef, PokemonType, Trainer
│     │  ├─ repository/            # repositórios Spring Data MongoDB
│     │  ├─ service/               # regras do CRUD (PokemonService, TrainerService)
│     │  └─ seed/                  # DatabaseSeeder + SqlScriptParser
│     └─ resources/
│        ├─ application.properties
│        └─ data/Script_Pokedex.sql   # cópia lida pelo seed
└─ frontend/                       # React + Vite
   ├─ .env.example                 # VITE_API_URL e credenciais do Supabase
   ├─ public/pokemon-placeholder.svg  # imagem padrão para Pokémon sem sprite
   └─ src/
      ├─ services/api.js           # chamadas à API (fetch)
      ├─ services/favorites.js     # favoritos no Supabase
      ├─ hooks/usePokedex.js       # carrega Pokémon/tipos e expõe o CRUD
      ├─ hooks/useTrainers.js      # carrega os treinadores
      ├─ hooks/useFavorites.js
      ├─ components/               # cards, modal, formulário, filtros...
      ├─ pages/                    # Home, Trainer, Favorites
      ├─ data/trainers-data.json   # só dados visuais dos treinadores
      └─ utils/pokemon.js          # sprites, cores de tipo, relacionados
```

## Modelagem no MongoDB

### Coleção `pokemons`

```json
{
  "_id": 25,
  "name": "Pikachu",
  "stats": {
    "hp": 35,
    "attack": 55,
    "defense": 30,
    "specialAttack": 50,
    "specialDefense": 40,
    "speed": 90
  },
  "types": [
    { "id": 5, "name": "Electric" }
  ]
}
```

### Coleção `types`

```json
{ "_id": 5, "name": "Electric" }
```

### Coleção `trainers`

```json
{
  "_id": 1,
  "name": "Ash",
  "badges": 9,
  "pokemonIds": [25, 3, 6, 9, 131, 143]
}
```

O `id` de cada entidade vira o `_id` do documento. O Spring Data também grava
um campo `_class` com o nome da classe Java, que a API não devolve.

### Por que os tipos ficam embutidos no Pokémon

No SQL, a ligação entre Pokémon e tipo fica na tabela `Rel_Pokemon_Type`. No
MongoDB, os tipos (`id` e `name`) foram copiados para dentro de cada Pokémon
porque:

- quase toda tela precisa dos tipos junto com o Pokémon (cards, filtro, modal),
  e assim uma única leitura já traz tudo, sem junção;
- cada Pokémon tem no máximo 2 tipos, então o array é pequeno e não cresce;
- os 18 tipos praticamente não mudam, então a cópia quase nunca precisa ser
  atualizada;
- o documento fica no mesmo formato que o frontend já usava.

A coleção `types` continua existindo como catálogo, usado para montar o filtro
e o formulário de cadastro (`GET /api/types`).

### Por que os treinadores guardam `pokemonIds`

A relação treinador → Pokémon (`Rel_Trainer_Pokemon`) virou um array de ids
dentro do treinador, como referência, sem copiar os Pokémon:

- um mesmo Pokémon aparece no time de vários treinadores (Pikachu, Alakazam,
  Dragonite...). Copiar o documento inteiro em cada time duplicaria dados;
- se um Pokémon for editado pela API, os times já mostram o dado novo, porque
  o frontend resolve os ids na lista atual de Pokémon;
- o time é uma lista curta de números, barata de guardar e de ler.

## Configuração do MongoDB Atlas

1. Crie uma conta em <https://www.mongodb.com/cloud/atlas/register>.
2. **Crie um cluster gratuito**: em *Clusters* → *Create*, escolha o plano
   **M0 (Free)**, um provedor e uma região próxima (ex.: São Paulo) e confirme.
3. **Crie um usuário do banco**: em *Security* → *Database Access* →
   *Add New Database User*, escolha autenticação por senha, defina usuário e
   senha e dê a permissão *Read and write to any database*.
4. **Libere o seu IP**: em *Security* → *Network Access* → *Add IP Address*,
   clique em *Add Current IP Address*. Para testes, dá para usar
   `0.0.0.0/0` (qualquer IP), mas não é recomendado deixar assim.
5. **Copie a connection string**: em *Clusters* → *Connect* → *Drivers*,
   copie a URI, que tem este formato:

   ```
   mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority
   ```

   Troque `USUARIO` e `SENHA` pelos dados do passo 3 e coloque o nome do banco
   (`pokedex`) logo depois de `.mongodb.net/`:

   ```
   mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?retryWrites=true&w=majority
   ```

   Se a senha tiver caracteres especiais (`@`, `:`, `/`, `#`...), use a versão
   codificada para URL (ex.: `@` vira `%40`).

### Definindo `MONGODB_URI`

O backend lê a conexão da variável `MONGODB_URI`. O `application.properties`
importa um arquivo `backend/.env` (não versionado) e usa o valor em
`spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/pokedex}`.
Sem a variável, tenta um MongoDB local em `localhost:27017`.

A conexão é criada por um bean `MongoClient` explícito
(`config/MongoConfig.java`), construído direto da URI. Isso garante que a URI
do Atlas seja sempre aplicada, sem depender da ordem da autoconfiguração.

**Forma recomendada — `backend/.env`.** Crie o arquivo `backend/.env` (já está
no `.gitignore`) com uma linha:

```
MONGODB_URI=mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?retryWrites=true&w=majority
```

É só rodar o backend normalmente; ele lê o `.env` sozinho.

**Alternativa — variável de ambiente no terminal.** Defina no mesmo terminal em
que vai rodar o backend.

Linux / macOS:

```bash
export MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?retryWrites=true&w=majority"
```

Windows (PowerShell):

```powershell
$env:MONGODB_URI = "mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?retryWrites=true&w=majority"
```

A variável vale só para aquele terminal. Ao abrir outro, defina de novo.

> ⚠️ **As credenciais não vão para o GitHub.** Nunca coloque a URI com
> usuário e senha no `application.properties` nem em outro arquivo versionado.
> O `backend/.env.example` é só um modelo; se você criar um `backend/.env` para
> guardar sua URI, ele já está no `.gitignore`.

## Como rodar

Pré-requisitos: **Java 25**, **Node.js 18+** e npm. O Maven não precisa ser
instalado, porque o projeto usa o Maven Wrapper.

### Backend

Com a `MONGODB_URI` definida no terminal:

Linux / macOS:

```bash
cd backend
./mvnw spring-boot:run
```

Windows (PowerShell):

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080/api`.

O CORS libera por padrão `http://localhost:5173` e `http://127.0.0.1:5173`
(o Vite). Para outra origem, defina `CORS_ALLOWED_ORIGINS` (separadas por
vírgula) antes de subir o backend.

Os testes (`./mvnw test`) não precisam de MongoDB: testam o parser do script
SQL e as regras do CRUD com repositórios simulados.

**Seed automático:** na primeira execução, se a coleção `pokemons` estiver
vazia, o `DatabaseSeeder` lê o `Script_Pokedex.sql` e cria as coleções
`types` (18 tipos), `pokemons` (151, com os tipos embutidos) e `trainers`
(com os `pokemonIds`). Nas execuções seguintes o seed é ignorado e o log mostra
`Seed ignorado: coleção 'pokemons' já possui N documento(s).` Para recriar os
dados do zero, apague as coleções no Atlas e rode o backend de novo.

### Frontend

Em outro terminal:

```bash
cd frontend
cp .env.example .env      # no PowerShell: Copy-Item .env.example .env
npm install
npm run dev               # http://localhost:5173
```

No `.env`, `VITE_API_URL` aponta para a API (padrão
`http://localhost:8080/api`). Preencha também as variáveis do Supabase para os
favoritos (veja `frontend/README.md`).

Se a API não estiver no ar, as páginas mostram "Não foi possível conectar à
API" com um botão para tentar de novo.

Outros comandos: `npm run build` (build de produção), `npm run lint` (ESLint).

## Endpoints da API

URL base: `http://localhost:8080/api`

| Método | Rota | Descrição | Body | Resposta |
| --- | --- | --- | --- | --- |
| GET | `/pokemons` | Lista todos os Pokémon | — | `200` + lista |
| GET | `/pokemons?name=pika` | Filtra por nome (contém, sem diferenciar maiúsculas) | — | `200` + lista |
| GET | `/pokemons?type=Fire` | Filtra pelo nome do tipo | — | `200` + lista |
| GET | `/pokemons/{id}` | Busca um Pokémon | — | `200` ou `404` |
| POST | `/pokemons` | Cadastra um Pokémon | Pokémon (ex. 1) | `201`, `400` ou `409` |
| PUT | `/pokemons/{id}` | Atualiza um Pokémon | Pokémon (ex. 2) | `200`, `400`, `404` ou `409` |
| DELETE | `/pokemons/{id}` | Exclui um Pokémon | — | `204` ou `404` |
| GET | `/types` | Lista os tipos | — | `200` + lista |
| GET | `/trainers` | Lista os treinadores (com `pokemonIds`) | — | `200` + lista |
| GET | `/trainers/{id}/pokemons` | Pokémon do time de um treinador | — | `200` ou `404` |

**Exemplo 1: `POST /api/pokemons`.** Sem `id` no corpo, a API usa o maior id
existente + 1 (o primeiro cadastro vira o 152).

```json
{
  "name": "Chikorita",
  "stats": {
    "hp": 45,
    "attack": 49,
    "defense": 65,
    "specialAttack": 49,
    "specialDefense": 65,
    "speed": 45
  },
  "types": [
    { "id": 4, "name": "Grass" }
  ]
}
```

**Exemplo 2: `PUT /api/pokemons/25`.**

```json
{
  "id": 25,
  "name": "Pikachu",
  "stats": {
    "hp": 40,
    "attack": 60,
    "defense": 35,
    "specialAttack": 55,
    "specialDefense": 45,
    "speed": 95
  },
  "types": [
    { "id": 5, "name": "Electric" }
  ]
}
```

Regras de validação:

- `name` obrigatório e único, sem diferenciar maiúsculas (repetido → `409`);
- cada atributo entre 1 e 255 (`400`);
- 1 ou 2 tipos, todos existentes em `types` (`400`). O `name` do tipo é
  sempre lido do catálogo, então basta mandar o `id`;
- no `PUT`, o `id` do corpo, se vier, tem que ser igual ao da URL (`400`).

O `DELETE` também tira o Pokémon do `pokemonIds` dos treinadores.

**Formato dos erros** (exemplo de um `404`):

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Pokémon 999 não encontrado"
}
```

O frontend mostra o campo `message` para o usuário.

### Testando com `requests.http`

O arquivo `backend/requests.http` tem exemplos prontos de todas as rotas. Ele
pode ser executado direto no VS Code (extensão **REST Client**) ou no
IntelliJ (HTTP Client nativo): abra o arquivo e clique em *Send Request* acima
de cada requisição.

## Observações

- Pokémon cadastrados pela interface (id acima de 151) não têm imagem na
  PokéAPI e aparecem com uma imagem padrão (`public/pokemon-placeholder.svg`).
- Excluir um Pokémon que estava nos favoritos também o remove dos favoritos.
- `frontend/src/data/trainers-data.json` guarda só dados visuais (cidade,
  cargo, tipo de especialidade e insígnia), que não existem no SQL. Os times
  vêm da API.
