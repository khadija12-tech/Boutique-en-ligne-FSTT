import { useId } from 'react'

export default function Champ({ label, erreur, aide, ...props }) {
  const id = useId()
  const message = erreur ?? aide
  return (
    <div className="champ">
      <label htmlFor={id}>{label}</label>
      <input id={id} aria-invalid={Boolean(erreur)} aria-describedby={message ? `${id}-msg` : undefined} {...props} />
      {message && (
        <small id={`${id}-msg`} className={erreur ? 'erreur' : undefined}>
          {message}
        </small>
      )}
    </div>
  )
}
