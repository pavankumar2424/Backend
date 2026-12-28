import { AlertCircle, LoaderCircle } from 'lucide-react'

export function Loading({ label = 'Loading...' }) {
  return <div className="loading"><LoaderCircle className="spin" size={20} /> {label}</div>
}
export function ErrorAlert({ error, onRetry }) {
  if (!error) return null
  const data = error?.response?.data
  return <div className="alert error" role="alert"><AlertCircle size={18} /><span>{data?.message || error.message || 'Unable to complete the request.'}</span>{onRetry && <button className="link-button" onClick={onRetry}>Retry</button>}</div>
}
export function EmptyState({ title, text }) {
  return <div className="empty-state"><strong>{title}</strong><span>{text}</span></div>
}
export function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null
  return <div className="pagination"><button disabled={page <= 0} onClick={() => onChange(page - 1)}>Previous</button><span>Page {page + 1} of {totalPages}</span><button disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</button></div>
}
