// @vitest-environment jsdom
import { cleanup, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import ProductBroadcastPage from './ProductBroadcastPage'

const mocks = vi.hoisted(() => ({
  api: { get: vi.fn() },
  toast: { ok: vi.fn(), error: vi.fn() },
}))

vi.mock('../api', () => ({
  api: mocks.api,
  errorMessage: () => 'Errore',
}))

vi.mock('../toast', () => ({
  useToast: () => mocks.toast,
}))

const customers = [
  {
    id: 1, name: 'Cliente autorizzato', phone: '333 123 4567', email: null, notes: null,
    typeId: 1, type: 'Ristorante', whatsappOptIn: true, whatsappOptInAt: '2026-12-01T10:00:00Z',
  },
  {
    id: 2, name: 'Cliente senza consenso', phone: '3339876543', email: null, notes: null,
    typeId: 1, type: 'Ristorante', whatsappOptIn: false, whatsappOptInAt: null,
  },
  {
    id: 3, name: 'Cliente senza numero', phone: null, email: null, notes: null,
    typeId: null, type: null, whatsappOptIn: true, whatsappOptInAt: '2026-12-01T10:00:00Z',
  },
  {
    id: 4, name: 'Cliente con numero non valido', phone: '123', email: null, notes: null,
    typeId: null, type: null, whatsappOptIn: true, whatsappOptInAt: '2026-12-01T10:00:00Z',
  },
]

const products = [
  {
    id: 10, name: 'Pere Abate', salePrice: 3.5, unit: 'kg', stock: 12,
  },
]

describe('product WhatsApp broadcasts', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.api.get.mockImplementation((path: string) => Promise.resolve(path === '/customers' ? customers : products))
  })

  afterEach(cleanup)

  it('prepares product messages only for opted-in customers with phone numbers', async () => {
    const user = userEvent.setup()
    render(<ProductBroadcastPage />)

    await screen.findByText('Cliente autorizzato')
    expect(screen.queryByText('Cliente senza consenso')).toBeNull()
    expect(screen.queryByText('Cliente senza numero')).toBeNull()
    expect(screen.queryByText('Cliente con numero non valido')).toBeNull()

    await user.click(screen.getByRole('checkbox', { name: /Pere Abate/ }))

    await waitFor(() => {
      const link = screen.getByRole('link', { name: 'Apri WhatsApp per Cliente autorizzato' })
      const url = new URL(link.getAttribute('href') ?? '')
      expect(url.pathname).toBe('/393331234567')
      expect(url.searchParams.get('text')).toContain('Pere Abate')
      expect(url.searchParams.get('text')).toContain('3,50')
      expect(url.searchParams.get('text')).toContain('kg')
    })
  })
})
