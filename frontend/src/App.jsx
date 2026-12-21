import { useCallback, useEffect, useState } from 'react'
import { get, post, remove } from './api'
import Explore from './components/Explore'
import RouteDetail from './components/RouteDetail'
import StopDetail from './components/StopDetail'
import Incidents from './components/Incidents'
import Alerts from './components/Alerts'

const TABS = [
  { id: 'explore', label: 'Explore' },
  { id: 'incidents', label: 'Incidents' },
  { id: 'alerts', label: 'My alerts' }
]

export default function App() {
  const [tab, setTab] = useState('explore')
  const [detail, setDetail] = useState(null)
  const [subs, setSubs] = useState([])
  const [toast, setToast] = useState('')
  const [reportSeed, setReportSeed] = useState(null)

  const notify = useCallback((msg) => {
    setToast(msg)
    setTimeout(() => setToast(''), 3500)
  }, [])

  const refreshSubs = useCallback(() => get('/subscriptions').then(setSubs).catch(() => {}), [])
  useEffect(() => { refreshSubs() }, [refreshSubs])

  const openRoute = (id) => setDetail({ type: 'route', id })
  const openStop = (id) => setDetail({ type: 'stop', id })

  const goTab = (id) => {
    setTab(id)
    setDetail(null)
  }

  const subscribe = async (routeId, stopId) => {
    try {
      await post('/subscriptions', { routeId: routeId || null, stopId: stopId || null })
      await refreshSubs()
      notify('Subscribed — you will be alerted about new reports.')
    } catch (e) {
      notify(e.message)
    }
  }

  const unsubscribe = async (id) => {
    try {
      await remove(`/subscriptions/${id}`)
      await refreshSubs()
      notify('Unsubscribed.')
    } catch (e) {
      notify(e.message)
    }
  }

  const reportIssue = (seed) => {
    setReportSeed(seed)
    setTab('incidents')
    setDetail(null)
  }

  const detailProps = {
    onBack: () => setDetail(null),
    onOpenRoute: openRoute,
    onOpenStop: openStop,
    onReportIssue: reportIssue,
    subs,
    subscribe,
    unsubscribe,
    notify
  }

  return (
    <>
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark">◉</span>
          <span>TransitPulse</span>
        </div>
        <nav>
          {TABS.map((t) => (
            <button key={t.id} className={tab === t.id && !detail ? 'active' : ''} onClick={() => goTab(t.id)}>
              {t.label}
              {t.id === 'alerts' && subs.length > 0 && <span className="nav-count">{subs.length}</span>}
            </button>
          ))}
        </nav>
      </header>

      <main className="page">
        {detail?.type === 'route' ? (
          <RouteDetail routeId={detail.id} {...detailProps} />
        ) : detail?.type === 'stop' ? (
          <StopDetail stopId={detail.id} {...detailProps} />
        ) : tab === 'explore' ? (
          <Explore onSelectRoute={openRoute} onSelectStop={openStop} />
        ) : tab === 'incidents' ? (
          <Incidents onOpenRoute={openRoute} onOpenStop={openStop} notify={notify} reportSeed={reportSeed} onSeedConsumed={() => setReportSeed(null)} />
        ) : (
          <Alerts subs={subs} unsubscribe={unsubscribe} notify={notify} />
        )}
      </main>

      {toast && <div className="toast">{toast}</div>}
    </>
  )
}
