import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { useState } from 'react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { CatalogItem, CityInfo } from '../api/types'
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

const trinity: CatalogItem = {
  id: 'place:1',
  kind: 'PLACE',
  city: 'DUBLIN',
  name: 'Trinity College',
  category: 'LANDMARK',
  area: 'CENTRE',
  lat: 53.3439,
  lng: -6.2546,
  description: '',
  free: true,
  admissionEur: null,
  stayMinutes: 45,
  priority: 5,
  locationKey: 'trinity',
  hours: [],
  startsAt: null,
  endsAt: null,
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
        <OriginPicker city={DUBLIN} catalog={[trinity]} origin={origin} onChange={setOrigin} />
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
        text: async () => '[]',
      }),
    )
  })

  afterEach(() => {
    cleanup()
    vi.unstubAllGlobals()
  })

  it('lets a stay be picked from the list and then changed again', () => {
    render(<Harness />)
    const input = screen.getByLabelText('Leave from')
    fireEvent.focus(input)
    fireEvent.click(screen.getByRole('button', { name: /Trinity College/ }))
    expect(screen.getByText('Current: Trinity College')).toBeInTheDocument()
    fireEvent.focus(input)
    fireEvent.click(screen.getByRole('button', { name: /Reset to Grafton Street/ }))
    expect(screen.getByText('Current: Grafton Street')).toBeInTheDocument()
  })

  it('does not submit the plan form when Enter picks a matching stay', () => {
    const onSubmit = vi.fn()
    render(<Harness onSubmit={onSubmit} />)
    const input = screen.getByLabelText('Leave from')
    fireEvent.focus(input)
    fireEvent.change(input, { target: { value: 'Trinity' } })
    fireEvent.keyDown(input, { key: 'Enter' })
    expect(screen.getByText('Current: Trinity College')).toBeInTheDocument()
    expect(onSubmit).not.toHaveBeenCalled()
  })
})
