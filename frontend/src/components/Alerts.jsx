import { useEffect, useState } from 'react'
import { get } from '../api'

export default function Alerts({ subs, unsubscribe, notify }) {
  const [incidents, setIncidents] = useState([])

  useEffect(() => {
    get('/incidents').then(setIncidents).catch(() => {})
  }, [subs])

  const relevant = incidents.filter((i) => subs.some((s) => (s.routeId && s.routeId === i.routeId) || (s.stopId && s.stopId === i.stopId)))

  return (
    <section className="stack">
      <div className="page-head">
        <div>
          <h1>My alerts</h1>
          <p className="muted">Routes and stops you're subscribed to. You'll be notified when a report matches.</p>
        </div>
      </div>

      {subs.length === 0 ? (
        <div className="panel empty-state">
          <h2>No subscriptions yet</h2>
          <p className="muted">
            Open a route or stop from <strong>Explore</strong> and hit “Subscribe to alerts” to get notified about disruptions.
          </p>
        </div>
      ) : (
        <div className="result-grid">
          {subs.map((s) => (
            <article className="result-card" key={s.id}>
              <span className="result-kind">{s.routeId ? 'ROUTE' : 'STOP'}</span>
              <strong>{s.routeName || s.stopName || 'Subscription'}</strong>
              <span className="muted">{s.stopName && s.routeName ? s.stopName : ''}</span>
              <button className="small danger" onClick={() => unsubscribe(s.id)}>Unsubscribe</button>
            </article>
          ))}
        </div>
      )}

      {relevant.length > 0 && (
        <div className="panel">
          <h2>Active reports on your subscriptions</h2>
          {relevant.map((i) => (
            <div className="alert-line" key={i.id}>
              <span className={`badge ${i.status.toLowerCase()}`}>{i.status}</span>
              <span>{i.title}</span>
              <span className="muted">{i.routeName || i.stopName || 'Network'}</span>
            </div>
          ))}
        </div>
      )}
    </section>
  )
}
