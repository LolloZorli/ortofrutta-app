// @vitest-environment jsdom
import { cleanup, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import ProductsPage from './ProductsPage'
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

const lookup = (id: number, code: string, name: string) => ({
  id,
  code,
  name,
  sortOrder: id,
  active: true,
  shortLabel: null,
  allowDecimals: null,
  rate: null,
})

const lookups = {
  CATEGORY: [lookup(1, 'FRUTTA', 'Frutta')],
  UNIT: [{ ...lookup(2, 'KG', 'Chilogrammo'), shortLabel: 'kg', allowDecimals: true }],
  VAT_RATE: [{ ...lookup(3, 'IVA_4', 'IVA 4%'), rate: 4 }],
  ORIGIN: [],
  WASTE_REASON: [],
  PAYMENT_METHOD: [],
  CUSTOMER_TYPE: [],
  SUPPLIER_TYPE: [],
  REGION: [],
  PROVINCE: [],
  CITY: [],
  STREET_TYPE: [],
  VARIETY: [lookup(4, 'PEAR_ABATE', 'Pera — Abate')],
  CULTIVATION_METHOD: [lookup(5, 'ORGANIC', 'Biologico')],
  QUALITY_GRADE: [lookup(6, 'EXTRA', 'Extra')],
  PACKAGING_TYPE: [lookup(7, 'CRATE', 'Cassetta')],
  STORAGE_CONDITION: [lookup(8, 'REFRIGERATED', 'Refrigerato')],
}

describe('product classifications', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.api.get.mockImplementation((path: string) => Promise.resolve(path === '/lookups' ? lookups : []))
    mocks.api.post.mockResolvedValue({})
  })

  afterEach(cleanup)

  it('saves selected product classifications as lookup ids', async () => {
    const user = userEvent.setup()
    render(
      <LookupsProvider>
        <ProductsPage />
      </LookupsProvider>,
    )

    await user.click(await screen.findByRole('button', { name: '+ Nuovo' }))
    await user.type(screen.getByLabelText('Nome'), 'Pere Abate biologiche')
    await user.type(screen.getByLabelText('Prezzo (€, IVA inclusa)'), '2,20')
    await user.selectOptions(screen.getByLabelText('Varietà (facoltativa)'), '4')
    await user.selectOptions(screen.getByLabelText('Metodo di coltivazione (facoltativo)'), '5')
    await user.selectOptions(screen.getByLabelText('Qualità (facoltativa)'), '6')
    await user.selectOptions(screen.getByLabelText('Confezione (facoltativa)'), '7')
    await user.selectOptions(screen.getByLabelText('Conservazione (facoltativa)'), '8')
    await user.click(screen.getByRole('button', { name: 'Salva' }))

    await waitFor(() => expect(mocks.api.post).toHaveBeenCalledWith(
      '/products',
      expect.objectContaining({
        varietyId: 4,
        cultivationMethodId: 5,
        qualityGradeId: 6,
        packagingTypeId: 7,
        storageConditionId: 8,
      }),
    ))
  })
})
