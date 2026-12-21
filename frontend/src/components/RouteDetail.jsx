import { useEffect, useState } from 'react'
import { get } from '../api'
import { fmtTime } from '../utils'
import MapView from './MapView'

export default function RouteDetail({ routeId, onBack, onOpenStop, onReportIssue, subs, subscribe, unsubscribe, notify }) {
  const [route, setRoute] = useState(null)
  const [stops, setStops] = useState([])
  const [trips, setTrips] = useState([])
  const [tripId, setTripId] = useState('')
  const [schedule, setSchedule] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    setRoute(null); setStops([]); setTrips([]); setTripId(''); setSchedule(null); setError('')
    get(`/routes/${routeId}`).then(setRoute).catch((e) => setError(e.message))
    get(`/routes/${routeId}/stops`).then(setStops).catch((e) => setError(e.message))
    get(`/routes/${routeId}/trips`).then((t) => {
      setTrips(t)
      if (t.length) setTripId(t[0].id)
    }).catch((e) => setError(e.message))
  }, [routeId])

  useEffect(() => {
    if (!tripId) { setSchedule(null); return }
    setSchedule(null)
    get(`/trips/${tripId}/schedule`).then(setSchedule).catch((e) => setError(e.message))
  }, [tripId])

  const subscribed = subs?.some((s) => s.routeId === routeId && !s.stopId)

  if (error) return <div className="detail"><button className="ghost" onClick={onBack}>← Back</button><p className="error">{error}</p></div>
  if (!route) return <div className="detail"><button className="ghost" onClick={onBack}>← Back</button><p className="muted">Loading route…</p></div>

  return (
    <div className="detail">
      <button className="ghost" onClick={onBack}>← Back to results</button>

      <section className="detail-hero panel">
        <div>
          <span className="eyebrow">{route.agencyName.toUpperCase()}</span>
          <h1>{route.shortName} <span className="detail-sub">{route.longName}</span></h1>
          <p className="muted">Route type {route.routeType} · {stops.length} stops · {trips.length} trips loaded</p>
        </div>
        <div className="detail-actions">
          <button
            className={subscribed ? 'ghost' : 'primary'}
            onClick={() => (subscribed ? unsubscribe(subs.find((s) => s.routeId === routeId && !s.stopId).id) : subscribe(routeId, null))}
          >
            {subscribed ? '✓ Subscribed' : 'Subscribe to alerts'}
          </button>
          <button className="ghost" onClick={() => onReportIssue({ routeId, routeName: `${route.agencyName} ${route.shortName}` })}>
            Report an issue
          </button>
        </div>
      </section>

      <section className="panel map-panel">
        <MapView
          center={stops.length ? [stops[0].latitude, stops[0].longitude] : [20.5937, 78.9629]}
          zoom={12}
          stops={stops.map((rs) => ({ id: rs.stopId, name: rs.stopName, latitude: rs.latitude, longitude: rs.longitude }))}
          routePath={stops.map((rs) => [rs.latitude, rs.longitude])}
          onSelectStop={onOpenStop}
        />
      </section>

      <div className="detail-grid">
        <section className="panel">
          <h2>Stops on this route</h2>
          <ol className="timeline">
            {stops.map((rs) => (
              <li key={rs.id}>
                <button className="timeline-stop" onClick={() => onOpenStop(rs.stopId)}>
                  <span className="seq">{rs.sequence}</span>
                  <span className="stop-name">{rs.stopName}</span>
                  {rs.distanceMeters != null && <span className="muted">{rs.distanceMeters} m</span>}
                </button>
              </li>
            ))}
          </ol>
          {stops.length === 0 && <p className="muted">No stop data for this route.</p>}
        </section>

        <section className="panel">
          <h2>Trip schedule</h2>
          <label className="field">
            <span>Select a trip</span>
            <select value={tripId} onChange={(e) => setTripId(e.target.value)}>
              {trips.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.tripHeadsign || t.tripId} · {t.startDate} → {t.endDate} · {t.serviceDays}
                </option>
              ))}
            </select>
          </label>
          {!schedule && tripId && <p className="muted">Loading timetable…</p>}
          {schedule && (
            <table className="timetable">
              <thead>
                <tr><th>#</th><th>Stop</th><th>Arrival</th><th>Departure</th></tr>
              </thead>
              <tbody>
                {schedule.map((st) => (
                  <tr key={`${st.stopId}-${st.sequence}`}>
                    <td>{st.sequence}</td>
                    <td>
                      <button className="link" onClick={() => onOpenStop(st.stopId)}>{st.stopName}</button>
                      {st.pickupType === 1 && <span className="tag">no pickup</span>}
                    </td>
                    <td>{fmtTime(st.arrivalTime)}</td>
                    <td>{fmtTime(st.departureTime)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
          {trips.length === 0 && <p className="muted">No trips found for this route.</p>}
        </section>
      </div>
    </div>
  )
}
