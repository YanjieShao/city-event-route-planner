import { useQuery } from '@tanstack/react-query'
import { useEffect, useMemo, useRef, useState } from 'react'
import { searchStays } from '../api/stays'
import type { CatalogItem, CityInfo } from '../api/types'
import { type StoredOrigin } from '../city/originStore'
import {
  localStaySuggestions,
  mergeStaySuggestions,
  remoteStaySuggestions,
  suggestionToOrigin,
  type StaySuggestion,
} from '../city/staySuggestions'

export function OriginPicker({
  city,
  catalog,
  origin,
  onChange,
}: {
  city: CityInfo
  catalog: CatalogItem[]
  origin: StoredOrigin
  onChange: (next: StoredOrigin) => void
}) {
  const [text, setText] = useState(origin.name)
  const [open, setOpen] = useState(false)
  const root = useRef<HTMLLabelElement>(null)

  useEffect(() => {
    setText(origin.name)
  }, [origin.name, city.id])

  useEffect(() => {
    function close(event: MouseEvent) {
      if (root.current && !root.current.contains(event.target as Node)) {
        setOpen(false)
        setText(origin.name)
      }
    }
    document.addEventListener('mousedown', close)
    return () => document.removeEventListener('mousedown', close)
  }, [origin.name])

  const searchText = text.trim() === origin.name.trim() ? '' : text
  const local = useMemo(() => localStaySuggestions(searchText, city, catalog), [searchText, city, catalog])
  const remoteQuery = useQuery({
    queryKey: ['stays', city.id, searchText.trim()],
    queryFn: () => searchStays(city.id, searchText.trim()),
    enabled: open && searchText.trim().length >= 2,
    staleTime: 30_000,
  })
  const options = useMemo(
    () => mergeStaySuggestions(local, remoteStaySuggestions(remoteQuery.data ?? [])),
    [local, remoteQuery.data],
  )

  function choose(row: StaySuggestion) {
    onChange(suggestionToOrigin(row))
    setText(row.name)
    setOpen(false)
  }

  function firstMatch(): StaySuggestion | undefined {
    const needle = text.trim().toLowerCase()
    if (!needle) {
      return options[0]
    }
    return options.find((row) => row.name.toLowerCase().includes(needle))
  }

  return (
    <label className="origin-field" ref={root}>
      Leave from
      <input
        value={text}
        onChange={(event) => {
          setText(event.target.value)
          setOpen(true)
        }}
        onFocus={(event) => {
          setOpen(true)
          event.target.select()
        }}
        onKeyDown={(event) => {
          if (event.key === 'Escape') {
            setOpen(false)
            setText(origin.name)
            return
          }
          if (event.key === 'Enter') {
            event.preventDefault()
            const match = firstMatch()
            if (match) {
              choose(match)
            }
          }
        }}
        placeholder={`${city.originName} or a hotel`}
        autoComplete="off"
        aria-autocomplete="list"
        aria-expanded={open}
        aria-label="Leave from"
      />
      {open ? (
        <ul className="origin-suggest" role="listbox">
          {options.map((row) => (
            <li key={row.id}>
              <button type="button" onClick={() => choose(row)}>
                <span>{row.name}</span>
                <span className="muted">{row.detail}</span>
              </button>
            </li>
          ))}
          {origin.kind !== 'city' ? (
            <li>
              <button
                type="button"
                onClick={() => choose({
                  id: 'city',
                  name: city.originName,
                  detail: `City meeting point · ${city.name}`,
                  lat: city.originLat,
                  lng: city.originLng,
                  kind: 'city',
                })}
              >
                <span>Reset to {city.originName}</span>
                <span className="muted">City meeting point</span>
              </button>
            </li>
          ) : null}
          {remoteQuery.isFetching ? (
            <li className="muted origin-suggest-status">Looking up hotels…</li>
          ) : null}
        </ul>
      ) : null}
    </label>
  )
}
