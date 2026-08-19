import { useEffect } from 'react'
import { CircleMarker, MapContainer, Marker, Polyline, Popup, TileLayer, useMap } from 'react-leaflet'
import { divIcon } from 'leaflet'
import type { CatalogItem, PlanStop } from '../api/types'
import { PlaceDetails } from './PlaceDetails'

type OriginPoint = {
  name: string
  lat: number
  lng: number
}

type Props = {
  items: CatalogItem[]
  selectedIds: Set<string>
  stops?: PlanStop[]
  onToggle?: (id: string) => void
  center: [number, number]
  timeZone?: string
  transitName?: string
  currency?: string
  origin?: OriginPoint | null
}

function MapSync({
  items,
  stops,
  origin,
}: {
  items: CatalogItem[]
  stops: PlanStop[]
  origin?: OriginPoint | null
}) {
  const map = useMap()
  useEffect(() => {
    const redraw = () => map.invalidateSize()
    redraw()
    const later = window.setTimeout(redraw, 80)
    window.addEventListener('resize', redraw)
    const points: [number, number][] = []
    if (origin) {
      points.push([origin.lat, origin.lng])
    }
    for (const point of stops.length > 0 ? stops : items) {
      points.push([point.lat, point.lng])
    }
    if (points.length > 0) {
      map.fitBounds(points, { padding: [36, 36], maxZoom: 15 })
    }
    return () => {
      window.clearTimeout(later)
      window.removeEventListener('resize', redraw)
    }
  }, [map, items, stops, origin])
  return null
}

function pin(n: number) {
  return divIcon({
    className: 'stop-pin',
    html: `<span>${n}</span>`,
    iconSize: [28, 28],
    iconAnchor: [14, 14],
    popupAnchor: [0, -14],
  })
}

function originPin() {
  return divIcon({
    className: 'origin-pin',
    html: '<span>★</span>',
    iconSize: [28, 28],
    iconAnchor: [14, 14],
    popupAnchor: [0, -14],
  })
}

export function CityMap({
  items,
  selectedIds,
  stops = [],
  onToggle,
  center,
  timeZone = 'Europe/Dublin',
  transitName = 'transit',
  currency = 'EUR',
  origin,
}: Props) {
  const line: [number, number][] = [
    ...(origin ? [[origin.lat, origin.lng] as [number, number]] : []),
    ...stops.map((stop) => [stop.lat, stop.lng] as [number, number]),
  ]
  const routed = new Set(stops.map((stop) => stop.candidateId))
  const byId = new Map(items.map((item) => [item.id, item]))
  const originName = origin?.name

  return (
    <div className="map-pane">
      <MapContainer key={`${center[0]}-${center[1]}`} center={center} zoom={14} scrollWheelZoom style={{ height: '100%', width: '100%' }}>
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> &copy; <a href="https://carto.com/attributions">CARTO</a>'
          url="https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png"
        />
        <MapSync items={items} stops={stops} origin={origin} />
        {origin ? (
          <Marker position={[origin.lat, origin.lng]} icon={originPin()}>
            <Popup>
              <div className="place-details">
                <strong>{origin.name}</strong>
                <div>Leave from here each morning. Hop 1 is the time from this point.</div>
              </div>
            </Popup>
          </Marker>
        ) : null}
        {items
          .filter((item) => !routed.has(item.id))
          .map((item) => (
            <CircleMarker
              key={item.id}
              center={[item.lat, item.lng]}
              radius={selectedIds.has(item.id) ? 8 : 5}
              pathOptions={{
                color: selectedIds.has(item.id) ? '#c46b3a' : '#1f3d2b',
                fillColor: selectedIds.has(item.id) ? '#c46b3a' : '#1f3d2b',
                fillOpacity: 0.55,
                weight: 1,
              }}
            >
              <Popup>
                <PlaceDetails item={item} currency={currency} timeZone={timeZone} />
                {onToggle ? (
                  <button type="button" className="map-add" onClick={() => onToggle(item.id)}>
                    {selectedIds.has(item.id) ? 'Remove from visit list' : 'Add to visit list'}
                  </button>
                ) : null}
              </Popup>
            </CircleMarker>
          ))}
        {line.length > 1 ? <Polyline positions={line} pathOptions={{ color: '#c46b3a', weight: 4 }} /> : null}
        {stops.map((stop, index) => (
          <Marker key={stop.candidateId} position={[stop.lat, stop.lng]} icon={pin(index + 1)}>
            <Popup>
              <PlaceDetails
                item={byId.get(stop.candidateId)}
                stop={stop}
                fromName={index === 0 ? originName : stops[index - 1]?.name}
                currency={currency}
                timeZone={timeZone}
                transitName={transitName}
              />
              {onToggle ? (
                <button type="button" className="map-add" onClick={() => onToggle(stop.candidateId)}>
                  {selectedIds.has(stop.candidateId) ? 'Remove from visit list' : 'Add to visit list'}
                </button>
              ) : null}
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  )
}
