import { useEffect, useRef } from 'react'

function displayDate(value) {
  return value ? new Date(value).toLocaleString() : null
}

export default function CandidateDetailsModal({ candidate, onClose }) {
  const dialogRef = useRef(null)
  const fullName = `${candidate.firstName} ${candidate.lastName}`
  const details = [
    ['Candidate ID', `#${candidate.id}`],
    ['Status', candidate.status],
    ['Email', candidate.email],
    ['Phone', candidate.phone],
    ['Location', candidate.location],
    ['Current title', candidate.currentTitle],
    ['Years of experience', candidate.yearsOfExperience],
    ['Expected salary', candidate.expectedSalary],
    ['Resume URL', candidate.resumeUrl],
    ['Notes', candidate.notes, true],
    ['Created at', displayDate(candidate.createdAt)],
    ['Updated at', displayDate(candidate.updatedAt)],
  ]

  useEffect(() => {
    const dialog = dialogRef.current
    if (!dialog) {
      return undefined
    }

    dialog.showModal()
    return () => dialog.close()
  }, [])

  return (
    <dialog
      ref={dialogRef}
      className="candidate-details-dialog"
      aria-labelledby="candidate-details-title"
      onCancel={(event) => {
        event.preventDefault()
        onClose()
      }}
      onClick={(event) => {
        if (event.target === event.currentTarget) {
          onClose()
        }
      }}
    >
      <div className="candidate-details-content">
        <div className="modal-heading">
          <div className="candidate-profile-heading">
            <div className="avatar candidate-profile-avatar" aria-hidden="true">
              {candidate.firstName.charAt(0)}
              {candidate.lastName.charAt(0)}
            </div>
            <div>
              <p className="eyebrow">CANDIDATE PROFILE</p>
              <h2 id="candidate-details-title">{fullName}</h2>
              <p>Complete candidate information</p>
            </div>
          </div>
          <button
            className="modal-close-button"
            type="button"
            onClick={onClose}
            aria-label="Close candidate details"
          >
            ×
          </button>
        </div>

        <dl className="candidate-info-grid">
          {details.map(([label, value, isWide]) => (
            <div
              className={`candidate-info-field${isWide ? ' candidate-info-field-wide' : ''}`}
              key={label}
            >
              <dt>{label}</dt>
              <dd>{value ?? '—'}</dd>
            </div>
          ))}
        </dl>
      </div>
    </dialog>
  )
}
