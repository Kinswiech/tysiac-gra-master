// Czerwony komunikat błędu (np. z API po polsku); role="alert" - czytniki ekranu go odczytają.
export function ErrorBanner({ message, onClose }: { message: string | null; onClose?: () => void }) {
  if (!message) return null
  return (
    <div className="error-banner" role="alert">
      <span>{message}</span>
      {onClose && (
        <button type="button" className="btn btn--link" onClick={onClose} aria-label="Zamknij komunikat">
          ×
        </button>
      )}
    </div>
  )
}
