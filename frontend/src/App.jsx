import { useEffect, useState, useCallback } from 'react'
import AppealList from './components/AppealList.jsx'
import AppealDetail from './components/AppealDetail.jsx'
import { fetchAppeals } from './api.js'

export default function App() {
  const [appeals, setAppeals] = useState([])
  const [selectedId, setSelectedId] = useState(null)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    fetchAppeals().then(setAppeals).catch(e => setError(e.message))
  }, [])

  useEffect(() => {
    load()
    const interval = setInterval(load, 15000) // light auto-refresh so sync/auto-close results show up
    return () => clearInterval(interval)
  }, [load])

  return (
    <div className="app">
      <header>
        <h1>Customer Appeals - Staff Intranet</h1>
        <p className="subtitle">Appeals sync from the public system automatically. Replies left unanswered for 7 days auto-close.</p>
      </header>

      {error && <p className="error">{error}</p>}

      <div className="layout">
        <div className="pane list-pane">
          <div className="pane-header">
            <h2>Appeals</h2>
            <span className="pane-count">{appeals.length}</span>
          </div>
          <AppealList appeals={appeals} selectedId={selectedId} onSelect={setSelectedId} />
        </div>
        <div className="pane detail-pane">
          <div className="pane-header">
            <h2>Details</h2>
          </div>
          <AppealDetail appealId={selectedId} onUpdated={load} />
        </div>
      </div>
    </div>
  )
}
