import { useEffect, useMemo, useState } from 'react'

const api = async (path, options) => {
  const response = await fetch(`/api${path}`, options)
  if (!response.ok) throw new Error(await response.text())
  return response.status === 204 ? null : response.json()
}

export default function App() {
  const [query, setQuery] = useState('')
  const [stops, setStops] = useState([])
  const [routes, setRoutes] = useState([])
  const [incidents, setIncidents] = useState([])
  const [error, setError] = useState('')
  const [report, setReport] = useState({ title: '', description: '', type: 'DELAY', routeId: '', stopId: '' })

  useEffect(() => {
    api('/stops').then(setStops).catch(e => setError(e.message))
    api('/routes').then(setRoutes).catch(e => setError(e.message))
    api('/incidents').then(setIncidents).catch(e => setError(e.message))
  }, [])

  const search = async (event) => {
    event.preventDefault()
    try {
      const [s, r] = await Promise.all([api(`/stops?q=${encodeURIComponent(query)}`), api(`/routes?q=${encodeURIComponent(query)}`)])
      setStops(s); setRoutes(r)
    } catch (e) { setError(e.message) }
  }

  const submitReport = async (event) => {
    event.preventDefault()
    try {
      await api('/incidents', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ ...report, routeId: report.routeId || null, stopId: report.stopId || null }) })
      setIncidents(await api('/incidents'))
      setReport({ title: '', description: '', type: 'DELAY', routeId: '', stopId: '' })
    } catch (e) { setError(e.message) }
  }

  const routeName = useMemo(() => Object.fromEntries(routes.map(r => [r.id, `${r.agencyName} ${r.shortName}`])), [routes])
  const stopName = useMemo(() => Object.fromEntries(stops.map(s => [s.id, s.name])), [stops])

  return <main>
    <header className="hero"><div><span className="eyebrow">PUBLIC TRANSIT INTELLIGENCE</span><h1>Know before you board.</h1><p>Search routes, view community-reported disruptions, and subscribe to the alerts that matter.</p></div><div className="pulse" /></header>
    <section className="layout">
      <div className="panel search-panel"><h2>Find transit</h2><form onSubmit={search}><input value={query} onChange={e => setQuery(e.target.value)} placeholder="Route, stop, or destination" /><button>Search</button></form><div className="results"><h3>Routes</h3>{routes.map(r => <article className="card" key={r.id}><strong>{r.shortName}</strong><span>{r.longName}</span><small>{r.agencyName}</small></article>)}</div><div className="results"><h3>Stops</h3>{stops.map(s => <article className="card" key={s.id}><strong>{s.name}</strong><span>{s.description || s.zoneId || 'Transit stop'}</span></article>)}</div></div>
      <div className="panel"><h2>Live community updates</h2>{error && <p className="error">{error}</p>}{incidents.length === 0 ? <p className="muted">No reports yet. Import a GTFS feed and start the conversation.</p> : incidents.map(i => <article className="incident" key={i.id}><div className="incident-top"><span className={`badge ${i.status.toLowerCase()}`}>{i.status}</span><span>{i.type}</span></div><h3>{i.title}</h3><p>{i.description}</p><small>{i.routeId ? routeName[i.routeId] || 'Route' : 'General'} · {i.stopId ? stopName[i.stopId] || 'Stop' : 'Network-wide'}</small></article>)}</div>
      <form className="panel report-form" onSubmit={submitReport}><h2>Report a disruption</h2><input required value={report.title} onChange={e => setReport({...report,title:e.target.value})} placeholder="Short title" /><textarea required value={report.description} onChange={e => setReport({...report,description:e.target.value})} placeholder="What is happening?" /><div className="form-grid"><select value={report.type} onChange={e => setReport({...report,type:e.target.value})}><option>DELAY</option><option>DIVERSION</option><option>STOP_CLOSED</option><option>OVERCROWDING</option><option>OTHER</option></select><select value={report.routeId} onChange={e => setReport({...report,routeId:e.target.value})}><option value="">Any route</option>{routes.map(r => <option key={r.id} value={r.id}>{r.shortName}</option>)}</select><select value={report.stopId} onChange={e => setReport({...report,stopId:e.target.value})}><option value="">Any stop</option>{stops.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}</select></div><button className="primary">Submit report</button></form>
    </section>
  </main>
}
