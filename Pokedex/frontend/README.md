# Pokédex Kanto

Aplicação web (React + Vite) que exibe os 151 Pokémon da região de Kanto com
busca, tela de detalhes, cadastro/edição/exclusão e seção de treinadores e
insígnias. Os dados vêm da API Spring Boot em `../backend` (veja o
`README.md` da pasta `Pokedex/`).

## Como rodar

Pré-requisitos: Node.js 18+, npm e a API do backend rodando.

```bash
cp .env.example .env   # ajuste VITE_API_URL e as chaves do Supabase
npm install     # instala as dependências
npm run dev     # sobe o servidor de desenvolvimento (http://localhost:5173)
npm run build   # gera a build de produção em dist/
npm run preview # pré-visualiza a build de produção
npm run lint    # roda o ESLint
```

## Estrutura

```
Pokedex/
├─ public/                 # favicon e ícones estáticos
├─ src/
│  ├─ components/
│  │  ├─ ApiStatus.jsx      # "Carregando..." / erro de conexão com a API
│  │  ├─ PokemonForm.jsx    # modal de cadastro/edição de Pokémon
│  │  ├─ PokemonModal.jsx   # modal de detalhes do Pokémon
│  │  ├─ PokemonModal.css
│  │  ├─ TrainersSection.jsx# seção de treinadores e insígnias
│  │  └─ TrainersSection.css
│  ├─ data/
│  │  └─ trainers-data.json # dados visuais dos treinadores (cidade, insígnia)
│  ├─ hooks/
│  │  ├─ usePokedex.js      # carrega Pokémon/tipos da API e expõe o CRUD
│  │  ├─ useTrainers.js     # carrega os treinadores da API
│  │  └─ useFavorites.js    # estado dos favoritos (carrega/alterna via Supabase)
│  ├─ lib/
│  │  └─ supabaseClient.js  # cliente do Supabase
│  ├─ pages/
│  │  ├─ Home.jsx           # Pokédex (busca + filtro + grid + modal)
│  │  ├─ Trainer.jsx        # seção de treinadores
│  │  └─ Favorites.jsx      # página de favoritos (Supabase)
│  ├─ services/
│  │  ├─ api.js             # chamadas à API Spring Boot (fetch)
│  │  └─ favorites.js       # leitura/escrita na tabela favorites
│  ├─ utils/
│  │  └─ pokemon.js         # helpers: sprites, cores de tipo, relacionados
│  ├─ App.jsx               # monta busca + grid + modal + treinadores
│  ├─ App.css
│  ├─ index.css
│  └─ main.jsx
└─ index.html
```

## Favoritos (Supabase)

A página **Favoritos** permite marcar Pokémon com um coração e salvá-los em um
banco de dados [Supabase](https://supabase.com/). Não há login: os favoritos
ficam em uma tabela pública compartilhada.

### 1. Variáveis de ambiente

Copie `.env.example` para `.env` e preencha com a URL da API e as credenciais
do seu projeto Supabase (Supabase > Project Settings > API):

```bash
VITE_API_URL=http://localhost:8080/api
VITE_SUPABASE_URL=https://SEU-PROJETO.supabase.co
VITE_SUPABASE_PUBLISHABLE_KEY=sua_publishable_key_aqui
```

O arquivo `.env` está no `.gitignore` e não deve ser commitado.

### 2. Tabela no Supabase

No SQL Editor do Supabase, rode:

```sql
create table public.favorites (
  pokemon_id integer primary key
    references public.pokemons(id) on delete cascade,
  created_at timestamptz default now()
);

alter table public.favorites enable row level security;

create policy "Leitura pública de favoritos"
  on public.favorites for select to anon, authenticated using (true);
create policy "Inserção pública de favoritos"
  on public.favorites for insert to anon, authenticated with check (true);
create policy "Remoção pública de favoritos"
  on public.favorites for delete to anon, authenticated using (true);
```

> A coluna `name` não é guardada em `favorites`: o nome do Pokémon vem da
> API (`GET /api/pokemons`) a partir do `pokemon_id`.
> A chave estrangeira para `public.pokemons(id)` só funciona se você já tiver
> criado e populado essa tabela. Se ainda não tiver a tabela `pokemons`, remova
> a linha `references public.pokemons(id) on delete cascade`.

### Como funciona

- `src/lib/supabaseClient.js`: cria o cliente do Supabase a partir do `.env`.
- `src/services/favorites.js`: funções `fetchFavorites`, `addFavorite` e
  `removeFavorite` que falam com a tabela `favorites`.
- `src/hooks/useFavorites.js`: hook que carrega os favoritos, mantém um `Set`
  de ids e expõe um `toggleFavorite` otimista (atualiza a UI na hora e desfaz
  se o Supabase retornar erro).
- `src/pages/Favorites.jsx`: página que mapeia os ids salvos de volta para os
  Pokémon vindos da API e reaproveita a `PokemonList` e o modal.
- Cada `PokemonCard` ganha um botão de coração (🤍 / ❤️) e o `Header` mostra o
  total de favoritos.

## Funcionalidades

### Detalhes do Pokémon (modal)

Clicar em qualquer card abre o `PokemonModal`, com:

- Arte oficial em alta resolução (PokéAPI), com fallback para o sprite menor
  e, por último, para a imagem padrão.
- Botões **✏️ Editar** (abre o formulário preenchido) e **🗑️ Excluir** (pede
  confirmação), que chamam a API.
- Número da Pokédex e tipos coloridos.
- Estatísticas base (HP, Ataque, Defesa, Ataque Esp., Defesa Esp., Velocidade)
  em barras de progresso, mais o total.
- Pokémon relacionados (mesmo tipo e próximos na numeração), clicáveis para
  navegar entre eles sem fechar o modal.
- Fecha com a tecla `Esc`, clique no fundo ou no botão ×.

### Cadastro, edição e exclusão

O botão **➕ Novo Pokémon** da Home abre o `PokemonForm`, com nome, os 6
atributos (1 a 255) e 1 ou 2 tipos vindos de `GET /api/types`. O mesmo
formulário é usado na edição. Depois de salvar ou excluir, a lista é
recarregada da API e a Home mostra uma mensagem de sucesso ou o erro devolvido
pela API.

### Treinadores e insígnias

A página **Treinadores** (`pages/Trainer.jsx`) e a `TrainersSection` buscam os
treinadores em `GET /api/trainers` e montam o time a partir dos `pokemonIds`.
A `TrainersSection` junta, pelo nome do treinador, os dados visuais do
`trainers-data.json` (cidade, cargo, tipo de especialidade e insígnia);
treinadores que não estão no JSON (ex.: Ash) recebem um visual padrão.
Clicar em um Pokémon do time abre o modal de detalhes correspondente.

### Imagens

As imagens vêm dos sprites oficiais da [PokéAPI](https://github.com/PokeAPI/sprites),
resolvidas pelo `id` do Pokémon. Pokémon com `id` acima de 151 (cadastrados
pela interface) usam a imagem padrão `public/pokemon-placeholder.svg`.

## Dados

- **API** (`src/services/api.js`): Pokémon com `id`, `name`, `stats` e
  `types`, os tipos e os treinadores com `pokemonIds`. A URL base vem de
  `VITE_API_URL` (padrão `http://localhost:8080/api`).
- `trainers-data.json`: só dados visuais dos treinadores (`name`, `city`,
  `role`, `specialtyType` e `badge` com nome e cor).

## Stack

- React 19
- Vite 8
- Supabase (`@supabase/supabase-js`) para os favoritos
- ESLint
