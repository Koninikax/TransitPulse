import { useEffect, useState } from 'react'
import { get } from '../api'
import { distanceKm } from '../utils'
import MapView from './MapView'

export default function StopDetail({ stopId, onBack, onOpenRoute, onOpenStop, onReportIssue, subs, subscribe, unsubscribe, notify }) {
  const [stop, setStop] = useState(null)
  const [routes, setRoutes] = useState([])
  const [nearby, setNearby] = useState([])
  const [position, setPosition] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    setStop(null); setRoutes([]); setError('')
    get(`/stops/${stopId}`).then(setStop).catch((e) => setError(e.message))
    get(`/stops/${stopId}/routes`).then(setRoutes).catch((e) => setError(e.message))
    get(`/stops/${stopId}`).then((s) =>
      get(`/stops/nearby?lat=${s.latitude}&lon=${s.longitude}&limit=15`).then(setNearby).catch(() => {})
    ).catch(() => {})
  }, [stopId])

  useEffect(() => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => setPosition({ latitude: pos.coords.latitude, longitude: pos.coords.longitude }),
        () => {},
        { timeout: 5000 }
      )
    }
  }, [])

  const subscribed = subs?.some((s) => s.stopId === stopId && !s.routeId)
  const distance = position && stop ? distanceKm(position.latitude, position.longitude, stop.latitude, stop.longitude) : null

  if (error) return <div className="detail"><button className="ghost" onClick={onBack}>← Back</button><p className="error">{error}</p></div>
  if (!stop) return <div className="detail"><button className="ghost" onClick={onBack}>← Back</button><p className="muted">Loading stop…</p></div>

  return (
    <div className="detail">
      <button className="ghost" onClick={onBack}>← Back to results</button>

      <section className="detail-hero panel">
        <div>
          <span className="eyebrow">TRANSIT STOP</span>
          <h1>{stop.name}</h1>
          <p className="muted">
            {stop.description || stop.zoneId || 'Stop'} · {stop.latitude.toFixed(5)}, {stop.longitude.toFixed(5)}
            {distance != null && ` · ${distance.toFixed(2)} km from you`}
          </p>
        </div>
        <div className="detail-actions">
          <button
            className={subscribed ? 'ghost' : 'primary'}
            onClick={() => (subscribed ? unsubscribe(subs.find((s) => s.stopId === stopId && !s.routeId).id) : subscribe(null, stopId))}
          >
            {subscribed ? '✓ Subscribed' : 'Subscribe to alerts'}
          </button>
          <button className="ghost" onClick={() => onReportIssue({ stopId, stopName: stop.name })}>
            Report an issue
          </button>
        </div>
      </section>

      <section className="panel map-panel">
        <MapView
          center={[stop.latitude, stop.longitude]}
          zoom={14}
          stops={nearby}
          userPosition={position}
          onSelectStop={onOpenStop}
        />
      </section>

      <section className="panel">
        <h2>Routes serving this stop</h2>
        {routes.length === 0 ? (
          <p className="muted">No routes serve this stop in the imported feeds.</p>
        ) : (
          <div className="result-grid">
            {routes.map((r) => (
              <button key={r.id} className="result-card route-card" onClick={() => onOpenRoute(r.id)}>
                <span className="result-kind">ROUTE</span>
                <strong>{r.agencyName} {r.shortName}</strong>
                <span className="muted">{r.longName}</span>
              </button>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
