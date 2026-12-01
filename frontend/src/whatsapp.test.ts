import { describe, expect, it } from 'vitest'
import { isValidWhatsAppPhone, whatsappLink } from './whatsapp'

describe('whatsappLink', () => {
  it('assumes the Italian prefix for local numbers and encodes the message', () => {
    expect(whatsappLink('333 123 4567', 'Ciao, mele!')).toBe(
      'https://wa.me/393331234567?text=Ciao%2C%20mele!',
    )
  })

  it('keeps an existing international prefix', () => {
    expect(whatsappLink('+39 333 123 4567', 'Novità')).toBe(
      'https://wa.me/393331234567?text=Novit%C3%A0',
    )
  })

  it('normalizes the international 00 prefix', () => {
    expect(whatsappLink('0039 333 123 4567', 'Novità')).toBe(
      'https://wa.me/393331234567?text=Novit%C3%A0',
    )
  })

  it('accepts plausible international numbers and rejects malformed lengths', () => {
    expect(isValidWhatsAppPhone('333 123 4567')).toBe(true)
    expect(isValidWhatsAppPhone('+1 202 555 0100')).toBe(true)
    expect(isValidWhatsAppPhone('123')).toBe(false)
    expect(isValidWhatsAppPhone('+1234567890123456')).toBe(false)
    expect(isValidWhatsAppPhone(null)).toBe(false)
  })
})
