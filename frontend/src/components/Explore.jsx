import { useEffect, useRef, useState } from 'react'
import { get } from '../api'
import { distanceKm } from '../utils'
import MapView from './MapView'

const CITIES = [
  { name: 'Bengaluru', lat: 12.9716, lon: 77.5946 },
  { name: 'Kolkata', lat: 22.5726, lon: 88.3639 },
  { name: 'Pune', lat: 18.5204, lon: 73.8567 }
]
const DEFAULT_CENTER = [CITIES[0].lat, CITIES[0].lon]

export default function Explore({ onSelectRoute, onSelectStop }) {
  const [query, setQuery] = useState('')
  const [agency, setAgency] = useState('')
  const [agencies, setAgencies] = useState([])
  const [routes, setRoutes] = useState([])
  const [stops, setStops] = useState([])
  const [tab, setTab] = useState('routes')
  const [nearby, setNearby] = useState([])
  const [incidents, setIncidents] = useState([])
  const [userPosition, setUserPosition] = useState(null)
  const [center, setCenter] = useState(DEFAULT_CENTER)
  const [loading, setLoading] = useState(false)
  const [geoLoading, setGeoLoading] = useState(false)
  const [error, setError] = useState('')
  const [searched, setSearched] = useState(false)
  const agenciesAnchor = useRef(null)
  const RADIUS_KM = 80

  const loadAgencies = async (lat, lon) => {
    try {
      const list = lat != null
        ? await get(`/agencies?lat=${lat}&lon=${lon}&radiusKm=${RADIUS_KM}`)
        : await get('/agencies')
      setAgencies(list)
      setAgency((prev) => (list.some((a) => a.agencyId === prev) ? prev : ''))
      agenciesAnchor.current = lat != null ? { lat, lon } : null
    } catch {}
  }

  const loadNearby = async (lat, lon) => {
    const results = await get(`/stops/nearby?lat=${lat}&lon=${lon}&limit=60`)
    const mapped = results.map((s) => ({ ...s, distance: distanceKm(lat, lon, s.latitude, s.longitude) }))
    setNearby(mapped)
    setStops(mapped)
  }

  const setMarker = async (lat, lon) => {
    const p = { latitude: lat, longitude: lon }
    setUserPosition(p)
    setCenter([lat, lon])
    try { await loadNearby(lat, lon) } catch {}
    const anchor = agenciesAnchor.current
    if (!anchor || Math.abs(anchor.lat - lat) > 0.05 || Math.abs(anchor.lon - lon) > 0.05) {
      loadAgencies(lat, lon)
    }
  }

  const rerunSearch = () => { if (searched) search() }
  const pickCity = async (city) => { await setMarker(city.lat, city.lon); rerunSearch() }
  const dropPin = (e) => { setMarker(e.latlng.lat, e.latlng.lng); rerunSearch() }

  useEffect(() => {
    loadAgencies()
    get('/incidents').then(setIncidents).catch(() => {})
    loadNearby(DEFAULT_CENTER[0], DEFAULT_CENTER[1]).catch(() => {})
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => { setMarker(pos.coords.latitude, pos.coords.longitude) },
        () => {},
        { timeout: 8000 }
      )
    }
  }, [])

  const search = async (event) => {
    event?.preventDefault()
    setLoading(true)
    setError('')
    try {
      const params = new URLSearchParams()
      if (query.trim()) params.set('q', query.trim())
      if (agency) params.set('agency', agency)
      if (userPosition) {
        params.set('lat', userPosition.latitude)
        params.set('lon', userPosition.longitude)
        params.set('radiusKm', RADIUS_KM)
      }
      const stopParams = new URLSearchParams({ q: query.trim() })
      if (userPosition) {
        stopParams.set('lat', userPosition.latitude)
        stopParams.set('lon', userPosition.longitude)
        stopParams.set('radiusKm', RADIUS_KM)
      }
      const [r, s] = await Promise.all([
        get(`/routes?${params}`),
        get(`/stops?${stopParams}`)
      ])
      setRoutes(r)
      setStops(s)
      setSearched(true)
      if (s.length) setTab('stops')
      else setTab('routes')
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  const locate = () => {
    if (!navigator.geolocation) {
      setError('Geolocation is not supported by this browser.')
      return
    }
    setGeoLoading(true)
    setError('')
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        setGeoLoading(false)
        await setMarker(pos.coords.latitude, pos.coords.longitude)
      },
      (e) => {
        setError('Could not get your location: ' + e.message)
        setGeoLoading(false)
      },
      { enableHighAccuracy: true, timeout: 10000 }
    )
  }

  const list = tab === 'routes' ? routes : stops

  return (
    <div className="map-dashboard">
      <MapView
        center={center}
        zoom={userPosition ? 13 : 11}
        stops={nearby}
        incidents={incidents}
        userPosition={userPosition}
        onSelectStop={onSelectStop}
        onMapClick={dropPin}
      />

      <div className="map-card search-card">
        <form onSubmit={search}>
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Route number, stop name, or destination…"
          />
          <div className="city-row">
            {CITIES.map((c) => (
              <button
                key={c.name}
                type="button"
                className={`city-chip ${userPosition && Math.abs(userPosition.latitude - c.lat) < 0.15 && Math.abs(userPosition.longitude - c.lon) < 0.15 ? 'active' : ''}`}
                onClick={() => pickCity(c)}
              >
                {c.name}
              </button>
            ))}
          </div>
          <div className="search-row">
            <select value={agency} onChange={(e) => setAgency(e.target.value)}>
              <option value="">All agencies</option>
              {agencies.map((a) => (
                <option key={a.agencyId} value={a.agencyId}>{a.agencyName}</option>
              ))}
            </select>
            <button className="primary" disabled={loading}>{loading ? '…' : 'Search'}</button>
            <button type="button" className="ghost" onClick={locate} disabled={geoLoading} title="Find stops near me">
              {geoLoading ? '…' : '◎'}
            </button>
          </div>
        </form>
        {error && <p className="error">{error}</p>}
        <p className="map-hint">Tip: click anywhere on the map to move the location marker.</p>
      </div>

      <div className="map-card results-card">
        <div className="results-tabs">
          <button className={tab === 'routes' ? 'active' : ''} onClick={() => setTab('routes')}>
            Routes <span>{routes.length}</span>
          </button>
          <button className={tab === 'stops' ? 'active' : ''} onClick={() => setTab('stops')}>
            Stops <span>{stops.length}</span>
          </button>
        </div>
        <div className="map-results">
          {!searched && routes.length === 0 && stops.length === 0 && <p className="muted">Search to find routes and stops, or tap a marker on the map.</p>}
          {searched && list.length === 0 && <p className="muted">No {tab} match your search.</p>}
          {tab === 'routes' &&
            routes.map((r) => (
              <button key={r.id} className="map-result" onClick={() => onSelectRoute(r.id)}>
                <span className="result-kind">ROUTE</span>
                <span className="result-main">
                  <strong>{r.shortName}</strong>
                  <span className="muted">{r.agencyName} · {r.longName}</span>
                </span>
                <span className="chev">›</span>
              </button>
            ))}
          {tab === 'stops' &&
            stops.map((s) => (
              <button key={s.id} className="map-result" onClick={() => onSelectStop(s.id)}>
                <span className="result-kind stop">STOP</span>
                <span className="result-main">
                  <strong>{s.name}</strong>
                  <span className="muted">{s.description || s.zoneId || ''}</span>
                </span>
                <span className="chev">›</span>
              </button>
            ))}
        </div>
      </div>

      <div className="map-legend">
        {nearby.length === 0 && (
          <span className="legend-warn">No transit data here — imported feeds cover Bengaluru, Kolkata &amp; Pune</span>
        )}
        <span><i className="dot stop-dot" /> Nearby stops ({nearby.length})</span>
        <span><i className="dot incident-dot-sm" /> Incident reports</span>
        <span><i className="dot user-dot" /> Location marker</span>
      </div>
    </div>
  )
}
