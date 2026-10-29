import { useState } from 'react'

interface AmountPickerProps {
  amounts: number[]
  confirmLabel: (amount: number) => string
  onConfirm: (amount: number) => void
  disabled: boolean
}

// Wybór kwoty krokiem 10 w granicach dozwolonych wartości.
export function AmountPicker({ amounts, confirmLabel, onConfirm, disabled }: AmountPickerProps) {
  const [index, setIndex] = useState(0)
  const safeIndex = Math.min(index, amounts.length - 1)
  const amount = amounts[safeIndex]

  return (
    <div className="amount">
      <button
        type="button"
        className="btn btn--round"
        aria-label="Mniej o 10"
        disabled={disabled || safeIndex === 0}
        onClick={() => setIndex(safeIndex - 1)}
      >
        −
      </button>
      <output className="amount__value" aria-live="polite">
        {amount}
      </output>
      <button
        type="button"
        className="btn btn--round"
        aria-label="Więcej o 10"
        disabled={disabled || safeIndex === amounts.length - 1}
        onClick={() => setIndex(safeIndex + 1)}
      >
        +
      </button>
      <button type="button" className="btn btn--primary" disabled={disabled} onClick={() => onConfirm(amount)}>
        {confirmLabel(amount)}
      </button>
    </div>
  )
}
