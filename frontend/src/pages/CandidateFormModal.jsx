import { useEffect, useRef } from 'react'

export default function CandidateFormModal({
  editingId,
  form,
  statusOptions,
  formError,
  saving,
  onChange,
  onClose,
  onDismissError,
  onSubmit,
}) {
  const dialogRef = useRef(null)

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
      className="candidate-dialog"
      aria-labelledby="candidate-dialog-title"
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
      <div className="candidate-modal-content">
        <div className="modal-heading">
          <div>
            <p className="eyebrow">{editingId === null ? 'NEW RECORD' : 'UPDATE RECORD'}</p>
            <h2 id="candidate-dialog-title">
              {editingId === null ? 'Add a candidate' : 'Edit candidate'}
            </h2>
            <p>
              {editingId === null
                ? 'Enter their basic details.'
                : `Candidate #${editingId}`}
            </p>
          </div>
          <button
            className="modal-close-button"
            type="button"
            onClick={onClose}
            aria-label="Close dialog"
            disabled={saving}
          >
            ×
          </button>
        </div>

        {formError && (
          <div className="error-banner modal-error" role="alert">
            <span>{formError}</span>
            <button type="button" onClick={onDismissError} aria-label="Dismiss error">
              ×
            </button>
          </div>
        )}

        <form className="candidate-form" onSubmit={onSubmit}>
          <label htmlFor="firstName">First name</label>
          <input
            autoFocus
            id="firstName"
            name="firstName"
            autoComplete="given-name"
            maxLength={100}
            placeholder="e.g. Jordan"
            value={form.firstName}
            onChange={onChange}
            required
          />
          <label htmlFor="lastName">Last name</label>
          <input
            id="lastName"
            name="lastName"
            autoComplete="family-name"
            maxLength={100}
            placeholder="e.g. Lee"
            value={form.lastName}
            onChange={onChange}
            required
          />
          <label htmlFor="email">Email</label>
          <input
            id="email"
            name="email"
            type="email"
            autoComplete="email"
            maxLength={255}
            value={form.email}
            onChange={onChange}
            required
          />
          <label htmlFor="phone">Phone</label>
          <input
            id="phone"
            name="phone"
            type="tel"
            maxLength={20}
            value={form.phone}
            onChange={onChange}
            required
          />
          <label htmlFor="location">Location</label>
          <input
            id="location"
            name="location"
            maxLength={150}
            value={form.location}
            onChange={onChange}
            required
          />
          <label htmlFor="currentTitle">Current title</label>
          <input
            id="currentTitle"
            name="currentTitle"
            maxLength={150}
            value={form.currentTitle}
            onChange={onChange}
          />
          <label htmlFor="yearsOfExperience">Years of experience</label>
          <input
            id="yearsOfExperience"
            name="yearsOfExperience"
            type="number"
            max="999.9"
            step="0.1"
            value={form.yearsOfExperience}
            onChange={onChange}
          />
          <label htmlFor="expectedSalary">Expected salary</label>
          <input
            id="expectedSalary"
            name="expectedSalary"
            type="number"
            max="9999999999.99"
            step="0.01"
            value={form.expectedSalary}
            onChange={onChange}
          />
          <label htmlFor="status">Status</label>
          <select
            id="status"
            name="status"
            value={form.status}
            onChange={onChange}
            required
          >
            <option value="" disabled>Select a status</option>
            {statusOptions.map((status) => (
              <option key={status} value={status}>{status}</option>
            ))}
          </select>
          <label htmlFor="resumeUrl">Resume URL</label>
          <input
            id="resumeUrl"
            name="resumeUrl"
            maxLength={500}
            value={form.resumeUrl}
            onChange={onChange}
          />
          <label htmlFor="notes">Notes</label>
          <textarea
            id="notes"
            name="notes"
            value={form.notes}
            onChange={onChange}
            rows={4}
          />
          <div className="modal-actions">
            <button
              className="secondary-button"
              type="button"
              onClick={onClose}
              disabled={saving}
            >
              Cancel
            </button>
            <button className="primary-button" type="submit" disabled={saving}>
              {saving
                ? 'Saving…'
                : editingId === null
                  ? 'Create candidate'
                  : 'Save changes'}
            </button>
          </div>
        </form>
      </div>
    </dialog>
  )
}
