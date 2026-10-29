import { type FormEvent, useState } from 'react'
import { ApiError } from '../api/client'
import { ErrorBanner } from '../components/layout/ErrorBanner'
import type { Player } from '../types/player'

interface StartPageProps {
  player: Player | null
  onLogin: (nickname: string, password: string) => Promise<void>
  onRegister: (nickname: string, password: string) => Promise<void>
  onGuest: () => Promise<void>
  onStart: () => Promise<void>
  starting: boolean
  error: string | null
}

// Ekran startowy: logowanie, założenie konta albo gra jako gość - potem nowa partia.
export function StartPage({ player, onLogin, onRegister, onGuest, onStart, starting, error }: StartPageProps) {
  return (
    <main className="start">
      <div className="start__card">
        <h1 className="start__title">Tysiąc</h1>
        {player ? (
          <>
            <ErrorBanner message={error} />
            <button type="button" className="btn btn--primary btn--wide" disabled={starting} onClick={() => void onStart()}>
              {starting ? 'Rozdaję…' : 'Nowa partia'}
            </button>
          </>
        ) : (
          <AccountForm onLogin={onLogin} onRegister={onRegister} onGuest={onGuest} />
        )}
      </div>
    </main>
  )
}

type Mode = 'login' | 'register'

function AccountForm({ onLogin, onRegister, onGuest }: Pick<StartPageProps, 'onLogin' | 'onRegister' | 'onGuest'>) {
  const [mode, setMode] = useState<Mode>('login')
  const [nickname, setNickname] = useState('')
  const [password, setPassword] = useState('')
  const [repeat, setRepeat] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const attempt = async (action: () => Promise<void>) => {
    setBusy(true)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Coś poszło nie tak – spróbuj ponownie')
    } finally {
      setBusy(false)
    }
  }

  const submit = (event: FormEvent) => {
    event.preventDefault()
    if (mode === 'register' && password !== repeat) {
      setError('Hasła nie są takie same')
      return
    }
    void attempt(() => (mode === 'login' ? onLogin(nickname, password) : onRegister(nickname, password)))
  }

  const switchMode = (next: Mode) => {
    setMode(next)
    setError(null)
  }

  return (
    <>
      <div className="start__tabs" role="tablist" aria-label="Konto">
        <button type="button" role="tab" aria-selected={mode === 'login'} onClick={() => switchMode('login')}>
          Logowanie
        </button>
        <button type="button" role="tab" aria-selected={mode === 'register'} onClick={() => switchMode('register')}>
          Załóż konto
        </button>
      </div>
      <form className="start__form" onSubmit={submit}>
        <label htmlFor="nickname">Nick</label>
        <input
          id="nickname"
          value={nickname}
          onChange={(e) => setNickname(e.target.value)}
          minLength={2}
          maxLength={20}
          autoComplete="username"
          required
        />
        <label htmlFor="password">Hasło</label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          minLength={6}
          maxLength={64}
          autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
          required
        />
        {mode === 'register' && (
          <>
            <label htmlFor="repeat">Powtórz hasło</label>
            <input
              id="repeat"
              type="password"
              value={repeat}
              onChange={(e) => setRepeat(e.target.value)}
              autoComplete="new-password"
              required
            />
          </>
        )}
        <ErrorBanner message={error} />
        <button type="submit" className="btn btn--primary btn--wide" disabled={busy}>
          {mode === 'login' ? 'Zaloguj' : 'Załóż konto'}
        </button>
      </form>
      <div className="start__divider">albo</div>
      <button type="button" className="btn btn--ghost btn--wide" disabled={busy} onClick={() => void attempt(onGuest)}>
        Graj jako gość
      </button>
    </>
  )
}
