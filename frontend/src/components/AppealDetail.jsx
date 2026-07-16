import { useEffect, useState } from 'react'
import { fetchAppeal, postResponse } from '../api'
import { STATUS_LABEL } from '../statusLabels'

export default function AppealDetail({ appealId, onUpdated }) {
  const [appeal, setAppeal] = useState(null)
  const [responseText, setResponseText] = useState('')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    if (!appealId) return
    setError('')
    fetchAppeal(appealId).then(setAppeal).catch(e => setError(e.message))
  }, [appealId])

  if (!appealId) {
    return <p className="empty">Select an appeal from the list to view details.</p>
  }
  if (error) {
    return <p className="error">{error}</p>
  }
  if (!appeal) {
    return <p className="empty">Loading...</p>
  }

  const canRespond = appeal.status !== 'CLOSED'

  async function handleSubmit(e) {
    e.preventDefault()
    if (!responseText.trim()) return
    setSaving(true)
    setError('')
    try {
      const updated = await postResponse(appeal.id, responseText)
      setAppeal(updated)
      setResponseText('')
      onUpdated?.()
    } catch (e) {
      setError(e.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="appeal-detail">
      <h2>#{appeal.id} - {appeal.subject}</h2>
      <p className="meta">
        From <strong>{appeal.customerName}</strong> &middot; submitted {new Date(appeal.submittedAt).toLocaleString()}
      </p>
      <p className="message-box">{appeal.message}</p>

      <div className="status-row">
        Status <span className={`badge badge-${appeal.status.toLowerCase()}`}>{STATUS_LABEL[appeal.status]}</span>
      </div>

      {appeal.officerResponse && (
        <div className="officer-response">
          <h3>Officer response</h3>
          <p>{appeal.officerResponse}</p>
          <p className="meta">Responded {new Date(appeal.respondedAt).toLocaleString()}</p>
        </div>
      )}

      {appeal.status === 'CLOSED' && (
        <p className="close-reason">Closed {new Date(appeal.closedAt).toLocaleString()} - {appeal.closeReason}</p>
      )}

      {canRespond && (
        <form onSubmit={handleSubmit} className="respond-form">
          <label htmlFor="response">
            {appeal.status === 'OPEN' ? 'Post a response' : 'Post an updated response'}
          </label>
          <textarea
            id="response"
            rows={4}
            value={responseText}
            onChange={e => setResponseText(e.target.value)}
            placeholder="Write your reply to the customer..."
          />
          {error && <p className="error">{error}</p>}
          <button type="submit" disabled={saving}>
            {saving ? 'Sending...' : 'Send response'}
          </button>
        </form>
      )}
    </div>
  )
}
