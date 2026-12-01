// @vitest-environment jsdom
import { cleanup, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import ContactsPage from './ContactsPage'
import { LookupsProvider } from '../lookups'

const mocks = vi.hoisted(() => ({
  api: { get: vi.fn(), post: vi.fn(), put: vi.fn() },
  toast: { ok: vi.fn(), error: vi.fn() },
}))

vi.mock('../api', () => ({
  api: mocks.api,
  errorMessage: () => 'Errore',
}))

vi.mock('../toast', () => ({
  useToast: () => mocks.toast,
}))

vi.mock('../auth', () => ({
  useAuth: () => ({
    can: (permission: string) => permission === 'CUSTOMERS_MANAGE',
    canAny: (...permissions: string[]) => permissions.includes('CUSTOMERS_MANAGE'),
  }),
}))

describe('customer WhatsApp consent', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.api.get.mockImplementation((path: string) => Promise.resolve(path === '/lookups'
      ? { CUSTOMER_TYPE: [], SUPPLIER_TYPE: [] }
      : []))
    mocks.api.post.mockResolvedValue({})
  })

  afterEach(cleanup)

  it('saves explicit consent with the customer phone number', async () => {
    const user = userEvent.setup()
    render(
      <LookupsProvider>
        <ContactsPage kind="customer" />
      </LookupsProvider>,
    )

    await user.click(await screen.findByRole('button', { name: '+ Nuovo cliente' }))
    await user.type(screen.getByLabelText('Nome'), 'Cliente consenziente')
    await user.type(screen.getByLabelText('Telefono / WhatsApp'), '3331234567')
    await user.click(screen.getByRole('checkbox', {
      name: 'Il cliente ha dato consenso a ricevere aggiornamenti WhatsApp',
    }))
    await user.click(screen.getByRole('button', { name: 'Salva' }))

    await waitFor(() => expect(mocks.api.post).toHaveBeenCalledWith(
      '/customers',
      expect.objectContaining({ phone: '3331234567', whatsappOptIn: true }),
    ))
  })
})
