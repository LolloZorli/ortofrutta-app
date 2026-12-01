import { useMemo, useState } from 'react'
import { api, errorMessage } from '../api'
import { Chip, Empty, ErrorBox, Field, Loading } from '../components/ui'
import { eur } from '../format'
import { useLoad } from '../hooks'
import { useToast } from '../toast'
import type { Customer, Product } from '../types'
import { isValidWhatsAppPhone, whatsappLink } from '../whatsapp'

export default function ProductBroadcastPage() {
  const toast = useToast()
  const customers = useLoad<Customer[]>(() => api.get('/customers'), [])
  const products = useLoad<Product[]>(() => api.get('/products'), [])
  const [typeFilter, setTypeFilter] = useState('')
  const [intro, setIntro] = useState('Ciao! Ecco gli aggiornamenti sui nostri prodotti:')
  const [selectedProductIds, setSelectedProductIds] = useState<number[]>([])

  const eligibleCustomers = useMemo(
    () => (customers.data ?? []).filter((customer) => customer.whatsappOptIn && isValidWhatsAppPhone(customer.phone)),
    [customers.data],
  )
  const customerTypes = useMemo(() => {
    const types = new Map<number, string>()
    for (const customer of eligibleCustomers) {
      if (customer.typeId !== null) types.set(customer.typeId, customer.type ?? 'Tipologia non disponibile')
    }
    return [...types].map(([id, name]) => ({ id, name })).sort((a, b) => a.name.localeCompare(b.name, 'it'))
  }, [eligibleCustomers])
  const recipients = eligibleCustomers.filter((customer) => {
    if (typeFilter === 'unassigned') return customer.typeId === null
    return !typeFilter || String(customer.typeId) === typeFilter
  })
  const selectedProducts = (products.data ?? []).filter((product) => selectedProductIds.includes(product.id))
  const message = [
    intro.trim(),
    ...selectedProducts.map((product) =>
      `• ${product.name}: ${eur(product.salePrice)}/${product.unit} · ${product.stock > 0 ? 'disponibile' : 'non disponibile'}`,
    ),
  ].filter(Boolean).join('\n')

  if ((customers.loading && !customers.data) || (products.loading && !products.data)) return <Loading />
  if (customers.error || products.error) {
    return (
      <ErrorBox
        message={customers.error ?? products.error ?? 'Impossibile caricare i dati'}
        onRetry={() => {
          customers.reload()
          products.reload()
        }}
      />
    )
  }
  if (!customers.data || !products.data) return <Loading />

  async function copyMessage() {
    try {
      await navigator.clipboard.writeText(message)
      toast.ok('Messaggio copiato')
    } catch (error) {
      toast.error(errorMessage(error) || 'Impossibile copiare il messaggio')
    }
  }

  function toggleProduct(id: number, checked: boolean) {
    setSelectedProductIds((current) => checked
      ? [...current, id]
      : current.filter((productId) => productId !== id))
  }

  return (
    <div className="stack">
      <div className="notice">
        Invio gratuito e manuale: il link apre la chat WhatsApp, ma devi controllare il destinatario e premere Invia.
        Sono inclusi solo clienti con numero e consenso WhatsApp attivo.
      </div>

      <Field label="Gruppo clienti">
        <select value={typeFilter} onChange={(event) => setTypeFilter(event.target.value)}>
          <option value="">Tutti i clienti consenzienti</option>
          <option value="unassigned">Senza tipologia</option>
          {customerTypes.map((type) => (
            <option key={type.id} value={type.id}>{type.name}</option>
          ))}
        </select>
      </Field>

      <Field label="Messaggio introduttivo" hint="Puoi personalizzare il testo prima di aprire le chat.">
        <textarea
          rows={3}
          maxLength={1000}
          value={intro}
          onChange={(event) => setIntro(event.target.value)}
        />
      </Field>

      <div className="stack">
        <strong>Prodotti da includere</strong>
        {products.data.length === 0 ? (
          <p className="muted">Nessun prodotto attivo da inserire nel messaggio.</p>
        ) : (
          <div className="list" style={{ maxHeight: 240, overflowY: 'auto' }}>
            {products.data.map((product) => (
              <label className="check-row" key={product.id}>
                <input
                  type="checkbox"
                  checked={selectedProductIds.includes(product.id)}
                  onChange={(event) => toggleProduct(product.id, event.target.checked)}
                />
                <span>{product.name} · {eur(product.salePrice)}/{product.unit}</span>
              </label>
            ))}
          </div>
        )}
      </div>

      <Field label="Anteprima del messaggio">
        <textarea rows={5} value={message} readOnly />
      </Field>
      <button className="btn" type="button" onClick={() => void copyMessage()} disabled={!message.trim()}>
        Copia messaggio
      </button>

      <div className="row between">
        <strong>Destinatari</strong>
        <Chip tone="blue">{recipients.length}</Chip>
      </div>
      {recipients.length === 0 ? (
        <Empty>Nessun cliente consenziente con numero valido in questo gruppo.</Empty>
      ) : (
        <div className="list">
          {recipients.map((customer) => (
            <div className="card row between wrap" key={customer.id}>
              <div>
                <div className="item-title">{customer.name}</div>
                <div className="item-sub">{customer.phone}{customer.type ? ` · ${customer.type}` : ''}</div>
              </div>
              <a
                className="btn btn-primary btn-sm"
                href={whatsappLink(customer.phone, message)}
                target="_blank"
                rel="noopener noreferrer"
                aria-label={`Apri WhatsApp per ${customer.name}`}
              >
                Apri WhatsApp
              </a>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
