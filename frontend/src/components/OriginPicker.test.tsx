import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { useState } from 'react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { CityInfo } from '../api/types'
import { cityMeetingPoint, type StoredOrigin } from '../city/originStore'
import { OriginPicker } from './OriginPicker'

const DUBLIN: CityInfo = {
  id: 'DUBLIN',
  name: 'Dublin',
  country: 'Ireland',
  timezone: 'Europe/Dublin',
  currency: 'EUR',
  originName: 'Grafton Street',
  originLat: 53.342,
  originLng: -6.2597,
  transitName: 'Luas',
}

function Harness({ onSubmit }: { onSubmit?: () => void }) {
  const [origin, setOrigin] = useState<StoredOrigin>(cityMeetingPoint(DUBLIN))
  const [client] = useState(() => new QueryClient({ defaultOptions: { queries: { retry: false } } }))
  return (
    <QueryClientProvider client={client}>
      <form
        onSubmit={(event) => {
          event.preventDefault()
          onSubmit?.()
        }}
      >
        <OriginPicker city={DUBLIN} origin={origin} onChange={setOrigin} />
        <p>Current: {origin.name}</p>
        <button type="submit">Build trip</button>
      </form>
    </QueryClientProvider>
  )
}

describe('OriginPicker', () => {
  beforeEach(() => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        text: async () => JSON.stringify([
          { name: 'The Merrion Hotel', lat: 53.3384, lng: -6.2526 },
          { name: 'The Shelbourne', lat: 53.3389, lng: -6.2564 },
        ]),
      }),
    )
  })

  afterEach(() => {
    cleanup()
    vi.unstubAllGlobals()
  })

  it('lets a named hotel be picked from the list and then changed again', async () => {
    render(<Harness />)
    const input = screen.getByLabelText('Leave from')
    fireEvent.focus(input)
    fireEvent.click(await screen.findByRole('button', { name: /The Merrion Hotel/ }))
    expect(screen.getByText('Current: The Merrion Hotel')).toBeInTheDocument()
    fireEvent.focus(input)
    fireEvent.click(screen.getByRole('button', { name: /Reset to Grafton Street/ }))
    expect(screen.getByText('Current: Grafton Street')).toBeInTheDocument()
  })

  it('does not submit the plan form when Enter picks a matching hotel', async () => {
    const onSubmit = vi.fn()
    render(<Harness onSubmit={onSubmit} />)
    const input = screen.getByLabelText('Leave from')
    fireEvent.focus(input)
    fireEvent.change(input, { target: { value: 'Merrion' } })
    await screen.findByRole('button', { name: /The Merrion Hotel/ })
    fireEvent.keyDown(input, { key: 'Enter' })
    expect(screen.getByText('Current: The Merrion Hotel')).toBeInTheDocument()
    expect(onSubmit).not.toHaveBeenCalled()
  })
})
