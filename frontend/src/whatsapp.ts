/** Crea un link WhatsApp; se manca il prefisso internazionale assume quello italiano (+39). */
function whatsappNumber(phone: string | null): string {
  const rawDigits = (phone ?? '').replace(/\D/g, '')
  const digits = rawDigits.startsWith('00') ? rawDigits.slice(2) : rawDigits
  return digits && (digits.startsWith('39') || digits.length > 10) ? digits : digits ? `39${digits}` : ''
}

export function whatsappLink(phone: string | null, text: string): string {
  return `https://wa.me/${whatsappNumber(phone)}?text=${encodeURIComponent(text)}`
}

export function isValidWhatsAppPhone(phone: string | null): boolean {
  const number = whatsappNumber(phone)
  return number.length >= 8 && number.length <= 15
}
