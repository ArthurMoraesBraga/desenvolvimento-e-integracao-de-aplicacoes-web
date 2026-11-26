import { useState } from 'react'
import Header from './components/Header'
import Home from './pages/Home'
import Trainers from './pages/Trainer'
import Favorites from './pages/Favorites'
import useFavorites from './hooks/useFavorites'
import usePokedex from './hooks/usePokedex'
import './App.css'

export default function App() {
  const [page, setPage] = useState('home')
  const [dark, setDark] = useState(true)
  const favorites = useFavorites()
  // Pokémon e tipos são carregados da API uma única vez e repassados às páginas.
  const pokedex = usePokedex()

  return (
    <div className={`app ${dark ? 'dark' : 'light'}`}>
      <Header
        page={page}
        onNavigate={setPage}
        dark={dark}
        onToggleTheme={() => setDark((d) => !d)}
        favoritesCount={favorites.ids.size}
      />
      <main className="app-main">
        {page === 'home' && <Home favorites={favorites} pokedex={pokedex} />}
        {page === 'trainers' && <Trainers pokedex={pokedex} />}
        {page === 'favorites' && (
          <Favorites
            favorites={favorites}
            pokedex={pokedex}
            onNavigateHome={() => setPage('home')}
          />
        )}
      </main>
    </div>
  )
}
