// Fixed support destinations. The renderer sends only an id; the main process opens
// the matching URL, so no arbitrary address can be requested from the page.

export type SupportLinkId = 'github' | 'sponsors' | 'kofi' | 'paypal'

export const supportLinks: Record<SupportLinkId, string> = {
  github: 'https://github.com/muvipattern',
  sponsors: 'https://github.com/sponsors/muvipattern',
  kofi: '',
  paypal: '',
}

export function supportLink(id: unknown): string | undefined {
  if (typeof id !== 'string' || !Object.hasOwn(supportLinks, id)) return undefined
  return supportLinks[id as SupportLinkId] || undefined
}
