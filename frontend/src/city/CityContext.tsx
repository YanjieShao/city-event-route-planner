import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { listCities } from '../api/cities'
import type { CityId, CityInfo } from '../api/types'

const STORAGE = 'cityroute.city'

type CityState = {
  city: CityInfo
  cities: CityInfo[]
  setCityId: (id: CityId) => void
}

const CityContext = createContext<CityState | null>(null)

const FALLBACK: CityInfo = {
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

export function CityProvider({ children }: { children: ReactNode }) {
  const [cities, setCities] = useState<CityInfo[]>([FALLBACK])
  const [cityId, setCityId] = useState<CityId>(() => {
    const stored = localStorage.getItem(STORAGE)
    return stored === 'AMSTERDAM' || stored === 'PRAGUE' || stored === 'KYOTO' || stored === 'DUBLIN'
      ? stored
      : 'DUBLIN'
  })

  useEffect(() => {
    void listCities()
      .then((rows) => {
        if (rows.length > 0) {
          setCities(rows)
        }
      })
      .catch(() => {
        /* keep fallback */
      })
  }, [])

  useEffect(() => {
    localStorage.setItem(STORAGE, cityId)
  }, [cityId])

  const city = useMemo(
    () => cities.find((item) => item.id === cityId) ?? cities[0] ?? FALLBACK,
    [cities, cityId],
  )

  return (
    <CityContext.Provider value={{ city, cities, setCityId }}>
      {children}
    </CityContext.Provider>
  )
}

export function useCity() {
  const value = useContext(CityContext)
  if (!value) {
    throw new Error('useCity must be used inside CityProvider')
  }
  return value
}
