import { STATUS_LABEL } from '../statusLabels'

export default function AppealList({ appeals, selectedId, onSelect }) {
  if (appeals.length === 0) {
    return <p className="empty">No appeals yet. Try submitting one via POST /appeals.</p>
  }

  return (
    <table className="appeal-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Customer</th>
          <th>Subject</th>
          <th>Status</th>
          <th className="col-updated">Last updated</th>
        </tr>
      </thead>
      <tbody>
        {appeals.map(a => (
          <tr
            key={a.id}
            className={a.id === selectedId ? 'selected' : ''}
            onClick={() => onSelect(a.id)}
          >
            <td className="col-id">{a.id}</td>
            <td className="col-customer">{a.customerName}</td>
            <td>{a.subject}</td>
            <td><span className={`badge badge-${a.status.toLowerCase()}`}>{STATUS_LABEL[a.status]}</span></td>
            <td className="col-updated">{new Date(a.lastUpdated).toLocaleString()}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
