import { useEffect, useRef, useState } from 'react'
import { get, post } from '../api'
import { timeAgo } from '../utils'

const TYPES = ['DELAY', 'DIVERSION', 'STOP_CLOSED', 'OVERCROWDING', 'OTHER']
const STATUSES = ['REPORTED', 'CONFIRMED', 'RESOLVED', 'EXPIRED']

function EntityPicker({ kind, value, onChange, placeholder }) {
  const [options, setOptions] = useState([])
  const [text, setText] = useState('')
  const [open, setOpen] = useState(false)
  const box = useRef(null)

  useEffect(() => {
    get(kind === 'route' ? '/routes' : '/stops').then(setOptions).catch(() => {})
  }, [kind])

  useEffect(() => {
    const close = (e) => { if (box.current && !box.current.contains(e.target)) setOpen(false) }
    document.addEventListener('mousedown', close)
    return () => document.removeEventListener('mousedown', close)
  }, [])

  const label = (o) => (kind === 'route' ? `${o.agencyName} ${o.shortName} — ${o.longName}` : o.name)
  const filtered = options.filter((o) => label(o).toLowerCase().includes(text.toLowerCase())).slice(0, 8)

  return (
    <div className="picker" ref={box}>
      <input
        value={text || (value ? label(value) : '')}
        placeholder={placeholder}
        onChange={(e) => { setText(e.target.value); setOpen(true) }}
        onFocus={() => setOpen(true)}
      />
      {value && <button type="button" className="picker-clear" onClick={() => { onChange(null); setText('') }}>×</button>}
      {open && !value && filtered.length > 0 && (
        <ul className="picker-list">
          {filtered.map((o) => (
            <li key={o.id}>
              <button type="button" onClick={() => { onChange(o); setText(label(o)); setOpen(false) }}>
                {label(o)}
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export default function Incidents({ onOpenRoute, onOpenStop, notify, reportSeed, onSeedConsumed }) {
  const [incidents, setIncidents] = useState([])
  const [typeFilter, setTypeFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [error, setError] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState({ title: '', description: '', type: 'DELAY', route: null, stop: null, latitude: '', longitude: '' })
  const [submitting, setSubmitting] = useState(false)

  const load = () => get('/incidents').then(setIncidents).catch((e) => setError(e.message))
  useEffect(() => { load() }, [])

  useEffect(() => {
    if (reportSeed) {
      setForm((f) => ({
        ...f,
        route: reportSeed.routeId ? { id: reportSeed.routeId, agencyName: '', shortName: reportSeed.routeName || '', longName: '' } : null,
        stop: reportSeed.stopId ? { id: reportSeed.stopId, name: reportSeed.stopName || '' } : null
      }))
      setShowForm(true)
      onSeedConsumed?.()
    }
  }, [reportSeed])

  const fillLocation = () => {
    navigator.geolocation?.getCurrentPosition(
      (pos) => setForm((f) => ({ ...f, latitude: pos.coords.latitude.toFixed(7), longitude: pos.coords.longitude.toFixed(7) })),
      () => notify('Could not get your location')
    )
  }

  const submit = async (e) => {
    e.preventDefault()
    setSubmitting(true)
    try {
      await post('/incidents', {
        title: form.title,
        description: form.description,
        type: form.type,
        routeId: form.route?.id || null,
        stopId: form.stop?.id || null,
        latitude: form.latitude ? parseFloat(form.latitude) : null,
        longitude: form.longitude ? parseFloat(form.longitude) : null
      })
      setForm({ title: '', description: '', type: 'DELAY', route: null, stop: null, latitude: '', longitude: '' })
      setShowForm(false)
      notify('Report submitted — thanks for helping the community!')
      load()
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  const verify = async (id, accurate) => {
    try {
      await post(`/incidents/${id}/verify?accurate=${accurate}`, {})
      notify(accurate ? 'Marked as accurate' : 'Marked as inaccurate')
      load()
    } catch (e) {
      notify(e.message)
    }
  }

  const visible = incidents.filter(
    (i) => (!typeFilter || i.type === typeFilter) && (!statusFilter || i.status === statusFilter)
  )

  return (
    <section className="stack">
      <div className="page-head">
        <div>
          <h1>Community reports</h1>
          <p className="muted">Delays, diversions and closures reported by riders like you.</p>
        </div>
        <button className="primary" onClick={() => setShowForm((v) => !v)}>
          {showForm ? 'Close form' : '+ Report a disruption'}
        </button>
      </div>

      {showForm && (
        <form className="panel report-form" onSubmit={submit}>
          <h2>Report a disruption</h2>
          <div className="form-grid">
            <input required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="Short title (e.g. Bus 501 delayed)" />
            <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
              {TYPES.map((t) => <option key={t}>{t}</option>)}
            </select>
          </div>
          <textarea required value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="What is happening? When did it start?" rows={3} />
          <div className="form-grid three">
            <EntityPicker kind="route" value={form.route} onChange={(route) => setForm({ ...form, route })} placeholder="Attach a route (optional)" />
            <EntityPicker kind="stop" value={form.stop} onChange={(stop) => setForm({ ...form, stop })} placeholder="Attach a stop (optional)" />
            <button type="button" className="ghost" onClick={fillLocation}>Use my location</button>
          </div>
          {(form.latitude || form.longitude) && (
            <p className="muted">Location attached: {form.latitude}, {form.longitude}</p>
          )}
          <button className="primary" disabled={submitting}>{submitting ? 'Submitting…' : 'Submit report'}</button>
        </form>
      )}

      <div className="filters">
        <select value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)}>
          <option value="">All types</option>
          {TYPES.map((t) => <option key={t}>{t}</option>)}
        </select>
        <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="">All statuses</option>
          {STATUSES.map((s) => <option key={s}>{s}</option>)}
        </select>
        <span className="muted">{visible.length} report{visible.length === 1 ? '' : 's'}</span>
      </div>

      {error && <p className="error">{error}</p>}
      {visible.length === 0 && !error && <p className="muted">No reports match these filters.</p>}

      <div className="incident-list">
        {visible.map((i) => (
          <article className="incident panel" key={i.id}>
            <div className="incident-top">
              <span className={`badge ${i.status.toLowerCase()}`}>{i.status}</span>
              <span className={`badge type-${i.type.toLowerCase()}`}>{i.type.replace('_', ' ')}</span>
              <span className="muted">{timeAgo(i.reportedAt)}</span>
            </div>
            <h3>{i.title}</h3>
            <p>{i.description}</p>
            <div className="incident-meta">
              {i.routeId && (
                <button className="link" onClick={() => onOpenRoute(i.routeId)}>
                  {i.routeName || 'Route'}
                </button>
              )}
              {i.stopId && (
                <button className="link" onClick={() => onOpenStop(i.stopId)}>
                  {i.stopName || 'Stop'}
                </button>
              )}
              {!i.routeId && !i.stopId && <span className="muted">Network-wide</span>}
            </div>
            <div className="incident-foot">
              <span className="muted">
                {i.confirmations > 0 && `✓ ${i.confirmations} confirmed`}
                {i.flags > 0 && ` · ⚑ ${i.flags} disputed`}
              </span>
              {i.status === 'REPORTED' && (
                <div className="verify-actions">
                  <button className="small success" onClick={() => verify(i.id, true)}>Accurate</button>
                  <button className="small danger" onClick={() => verify(i.id, false)}>Inaccurate</button>
                </div>
              )}
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}
