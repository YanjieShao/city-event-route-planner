import { CircleMarker, MapContainer, Polyline, Popup, TileLayer } from 'react-leaflet'
import type { CatalogItem, PlanStop } from '../api/types'

const DUBLIN: [number, number] = [53.344, -6.26]

type Props = {
  items: CatalogItem[]
  selectedIds: Set<string>
  stops?: PlanStop[]
  onToggle?: (id: string) => void
}

export function CityMap({ items, selectedIds, stops = [], onToggle }: Props) {
  const line = stops.map((stop) => [stop.lat, stop.lng] as [number, number])

  return (
    <div className="map-pane">
      <MapContainer center={DUBLIN} zoom={14} scrollWheelZoom style={{ height: '100%', minHeight: '420px' }}>
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      {items.map((item) => (
        <CircleMarker
          key={item.id}
          center={[item.lat, item.lng]}
          radius={selectedIds.has(item.id) ? 10 : 6}
          pathOptions={{
            color: selectedIds.has(item.id) ? '#c46b3a' : '#1f3d2b',
            fillColor: item.kind === 'EVENT' ? '#c46b3a' : '#1f3d2b',
            fillOpacity: 0.85,
          }}
          eventHandlers={
            onToggle
              ? {
                  click: () => onToggle(item.id),
                }
              : undefined
          }
        >
          <Popup>
            <strong>{item.name}</strong>
            <div>
              {item.category} · {item.area.replaceAll('_', ' ')}
            </div>
          </Popup>
        </CircleMarker>
      ))}
      {line.length > 1 ? <Polyline positions={line} pathOptions={{ color: '#c46b3a', weight: 3 }} /> : null}
      </MapContainer>
    </div>
  )
}
