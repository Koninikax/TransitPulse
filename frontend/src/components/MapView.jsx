import { useEffect } from 'react'
import { MapContainer, TileLayer, Marker, Popup, CircleMarker, Polyline, useMap } from 'react-leaflet'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

const DARK_TILES = 'https://server.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Dark_Gray_Base/MapServer/tile/{z}/{y}/{x}'
const ATTRIBUTION = 'Tiles &copy; Esri &mdash; Esri, HERE, Garmin, &copy; OpenStreetMap contributors'

const userIcon = L.divIcon({
  className: 'user-marker',
  html: '<div class="user-pulse"></div>',
  iconSize: [18, 18],
  iconAnchor: [9, 9]
})

const incidentIcon = (status) =>
  L.divIcon({
    className: 'incident-marker',
    html: `<div class="incident-dot ${status.toLowerCase()}"></div>`,
    iconSize: [16, 16],
    iconAnchor: [8, 8]
  })

function FlyTo({ center, zoom }) {
  const map = useMap()
  useEffect(() => {
    if (center) map.flyTo(center, zoom ?? map.getZoom(), { duration: 0.8 })
  }, [center?.[0], center?.[1]])
  return null
}

export default function MapView({ center, zoom = 13, stops = [], incidents = [], routePath = null, userPosition = null, onSelectStop, onMapClick }) {
  return (
    <MapContainer center={center} zoom={zoom} className="map" scrollWheelZoom maxZoom={16} minZoom={3} onClick={onMapClick}>
      <TileLayer url={DARK_TILES} attribution={ATTRIBUTION} />
      <FlyTo center={center} zoom={zoom} />

      {routePath && routePath.length > 1 && (
        <Polyline positions={routePath} pathOptions={{ color: '#38bdf8', weight: 5, opacity: 0.9 }} />
      )}

      {stops.map((s) => (
        <CircleMarker
          key={s.id}
          center={[s.latitude, s.longitude]}
          radius={s.distance != null ? Math.max(5, 10 - s.distance / 2) : 7}
          pathOptions={{ color: '#0ea5e9', weight: 2, fillColor: '#38bdf8', fillOpacity: 0.85 }}
        >
          <Popup>
            <div className="map-popup">
              <strong>{s.name}</strong>
              {s.distance != null && <span>{s.distance.toFixed(2)} km away</span>}
              {onSelectStop && <button onClick={() => onSelectStop(s.id)}>View stop →</button>}
            </div>
          </Popup>
        </CircleMarker>
      ))}

      {incidents.map((i) =>
        i.latitude != null && i.longitude != null ? (
          <Marker key={i.id} position={[Number(i.latitude), Number(i.longitude)]} icon={incidentIcon(i.status)}>
            <Popup>
              <div className="map-popup">
                <strong>{i.title}</strong>
                <span>
                  {i.type} · {i.status}
                </span>
              </div>
            </Popup>
          </Marker>
        ) : null
      )}

      {userPosition && (
        <Marker position={[userPosition.latitude, userPosition.longitude]} icon={userIcon}>
          <Popup>You are here</Popup>
        </Marker>
      )}
    </MapContainer>
  )
}
