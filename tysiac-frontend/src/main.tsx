// Style ładowane globalnie: tokens (kolory, odstępy), base (przyciski, nagłówek),
// table (stół i nakładka), cards (karty), side (tabela wyników, lewy), pages (start, statystyki).
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import App from './App'
import './styles/tokens.css'
import './styles/base.css'
import './styles/table.css'
import './styles/cards.css'
import './styles/side.css'
import './styles/pages.css'

// Punkt startowy frontendu: montuje <App /> w <div id="root"> z index.html. StrictMode w trybie deweloperskim
// wykrywa błędy (np. efekty bez sprzątania).
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
