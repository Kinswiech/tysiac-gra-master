// Konfiguracja Vitest: dopasowania z jest-dom (np. toBeInTheDocument, toBeDisabled).
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

// Po każdym teście czyścimy wyrenderowane komponenty.
afterEach(() => cleanup())
