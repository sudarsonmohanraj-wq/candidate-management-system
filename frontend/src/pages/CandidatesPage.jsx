import { useEffect, useState } from 'react'
import { createCandidate } from '../api/createCandidate'
import { deleteCandidateRequest } from '../api/deleteCandidate'
import { getCandidates } from '../api/getCandidates'
import { updateCandidate } from '../api/updateCandidate'
import CandidateFormModal from './CandidateFormModal'
import CandidateDetailsModal from './CandidateDetailsModal'

const EMPTY_FORM = {
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  location: '',
  currentTitle: '',
  yearsOfExperience: '',
  expectedSalary: '',
  status: '',
  resumeUrl: '',
  notes: '',
}
const PAGE_SIZE = 5
const PAGE_BUTTON_COUNT = 10
const SEARCH_COLUMNS = [
  { key: 'candidate', label: 'Candidate' },
  { key: 'candidateId', label: 'Candidate ID' },
  { key: 'email', label: 'Email' },
  { key: 'phone', label: 'Phone' },
  { key: 'location', label: 'Location' },
  { key: 'currentTitle', label: 'Current title' },
  { key: 'yearsOfExperience', label: 'Years of experience' },
  { key: 'expectedSalary', label: 'Expected salary' },
  { key: 'status', label: 'Status' },
  { key: 'notes', label: 'Notes' },
  { key: 'createdAt', label: 'Created at' },
  { key: 'updatedAt', label: 'Updated at' },
]
const EMPTY_FILTERS = Object.fromEntries(SEARCH_COLUMNS.map(({ key }) => [key, '']))
const STATUS_OPTIONS = ['NEW', 'SCREENING', 'INTERVIEWING', 'OFFERED', 'HIRED', 'REJECTED']

function candidateFormPayload(form) {
  return {
    ...form,
    currentTitle: form.currentTitle.trim() || null,
    yearsOfExperience: form.yearsOfExperience === '' ? null : Number(form.yearsOfExperience),
    expectedSalary: form.expectedSalary === '' ? null : Number(form.expectedSalary),
    resumeUrl: form.resumeUrl.trim() || null,
    notes: form.notes.trim() || null,
  }
}

function candidateFormValues(candidate) {
  return Object.fromEntries(
    Object.keys(EMPTY_FORM).map((key) => [key, candidate[key] ?? '']),
  )
}

export default function CandidatesPage({ token, onLogout, onSearch }) {
  const [candidates, setCandidates] = useState([])
  const [totalCandidates, setTotalCandidates] = useState(0)
  const [viewingCandidate, setViewingCandidate] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [isFormOpen, setIsFormOpen] = useState(false)
  const [formError, setFormError] = useState('')
  const [pageError, setPageError] = useState('')
  const [isSearchOpen, setIsSearchOpen] = useState(false)
  const [filters, setFilters] = useState(EMPTY_FILTERS)
  const [appliedFilters, setAppliedFilters] = useState(EMPTY_FILTERS)
  const [page, setPage] = useState(1)
  const normalizedFilters = Object.fromEntries(
    SEARCH_COLUMNS.map(({ key }) => [key, (appliedFilters[key] ?? '').trim().toLowerCase()]),
  )
  const filteredCandidates = candidates.filter((candidate) => {
    return SEARCH_COLUMNS.every(({ key }) => {
      const searchValue = normalizedFilters[key]
      if (!searchValue) {
        return true
      }
      const value = key === 'candidate'
        ? `${candidate.firstName} ${candidate.lastName}`
        : key === 'candidateId'
          ? candidate.id
          : candidate[key]
      return String(value ?? '').toLowerCase().includes(searchValue)
    })
  })
  const pageCount = Math.max(1, Math.ceil(totalCandidates / PAGE_SIZE))
  const currentPage = Math.min(page, pageCount)
  const firstVisiblePage = Math.max(
    1,
    Math.min(
      currentPage - Math.floor((PAGE_BUTTON_COUNT - 1) / 2),
      pageCount - PAGE_BUTTON_COUNT + 1,
    ),
  )
  const lastVisiblePage = Math.min(pageCount, firstVisiblePage + PAGE_BUTTON_COUNT - 1)
  const visiblePageNumbers = Array.from(
    { length: lastVisiblePage - firstVisiblePage + 1 },
    (_, index) => firstVisiblePage + index,
  )
  const pageNumbers = [...new Set([
    ...(firstVisiblePage > 1 ? [1] : []),
    ...visiblePageNumbers,
    ...(pageCount > 1 ? [pageCount - 1, pageCount] : []),
  ])].sort((first, second) => first - second)
  const pageItems = pageNumbers.reduce((items, pageNumber, index) => {
    if (index > 0) {
      const previousPage = pageNumbers[index - 1]
      const gap = pageNumber - previousPage
      if (gap === 2) {
        items.push(previousPage + 1)
      } else if (gap > 2) {
        items.push(`ellipsis-${index}`)
      }
    }
    items.push(pageNumber)
    return items
  }, [])
  const visibleCandidates = filteredCandidates

  useEffect(() => {
    const controller = new AbortController()

    async function loadCandidates() {
      try {
        const result = await getCandidates(token, controller.signal, currentPage - 1, PAGE_SIZE)
        setCandidates(result.content)
        setTotalCandidates(result.totalElements)
      } catch (requestError) {
        if (requestError.name !== 'AbortError') {
          if (requestError.status === 401) {
            onLogout()
          } else {
            setPageError(requestError.message)
          }
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadCandidates()
    return () => controller.abort()
  }, [token, onLogout, currentPage])

  function updateField(event) {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  function updateFilter(event) {
    setFilters((current) => ({ ...current, [event.target.name]: event.target.value }))
  }

  function submitSearch(event) {
    event.preventDefault()
    const currentFilters = { ...filters }
    setAppliedFilters(currentFilters)
    setPage(1)
    if (onSearch) {
      onSearch(currentFilters)
    } else {
      console.log('Candidate filters:', currentFilters)
    }
  }

  function cancelSearch() {
    setFilters(EMPTY_FILTERS)
    setAppliedFilters(EMPTY_FILTERS)
    setIsSearchOpen(false)
    setPage(1)
  }

  function startEditing(candidate) {
    setEditingId(candidate.id)
    setForm(candidateFormValues(candidate))
    setFormError('')
    setIsFormOpen(true)
  }

  function openCreateForm() {
    setEditingId(null)
    setForm(EMPTY_FORM)
    setFormError('')
    setIsFormOpen(true)
  }

  function closeForm() {
    if (saving) {
      return
    }
    setIsFormOpen(false)
    setEditingId(null)
    setForm(EMPTY_FORM)
    setFormError('')
  }

  async function submitCandidate(event) {
    event.preventDefault()
    setSaving(true)
    setFormError('')

    try {
      const savedCandidate =
        editingId === null
          ? await createCandidate(candidateFormPayload(form), token)
          : await updateCandidate(editingId, candidateFormPayload(form), token)
      setCandidates((current) =>
        editingId === null
          ? [...current, savedCandidate]
          : current.map((candidate) =>
              candidate.id === savedCandidate.id ? savedCandidate : candidate,
            ),
      )
      if (editingId === null) {
        setTotalCandidates((current) => current + 1)
      }
      setPage(1)
      setIsFormOpen(false)
      setEditingId(null)
      setForm(EMPTY_FORM)
    } catch (requestError) {
      if (requestError.status === 401) {
        onLogout()
      } else {
        setFormError(requestError.message)
      }
    } finally {
      setSaving(false)
    }
  }

  async function deleteCandidate(candidate) {
    if (!window.confirm(`Delete ${candidate.firstName} ${candidate.lastName}?`)) {
      return
    }

    setPageError('')
    try {
      await deleteCandidateRequest(candidate.id, token)
      setCandidates((current) =>
        current.filter((item) => item.id !== candidate.id),
      )
      setTotalCandidates((current) => Math.max(0, current - 1))
      setPage(1)
      if (editingId === candidate.id) {
        closeForm()
      }
    } catch (requestError) {
      if (requestError.status === 401) {
        onLogout()
      } else {
        setPageError(requestError.message)
      }
    }
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <div className="topbar-heading">
          <h1>Candidate directory</h1>
          <p>Keep your candidate information organized.</p>
        </div>
        <div className="topbar-actions">
          <button className="sign-out-button" type="button" onClick={onLogout}>
            Sign out
          </button>
        </div>
      </header>

      {pageError && (
        <div className="error-banner" role="alert">
          <span>{pageError}</span>
          <button type="button" onClick={() => setPageError('')} aria-label="Dismiss error">
            ×
          </button>
        </div>
      )}

      <section className="panel directory-panel">
          <div className="directory-heading">
            <div>
              <h2>All candidates</h2>
              <p>Candidate records in your workspace</p>
            </div>
            <div className="directory-heading-actions">
              <div className="candidate-count">
                <span>{totalCandidates.toLocaleString()}</span>
                <span>{totalCandidates === 1 ? 'candidate' : 'candidates'}</span>
              </div>
              <button className="primary-button add-candidate-button" type="button" onClick={openCreateForm}>
                <span aria-hidden="true">+</span>
                Add Candidate
              </button>
            </div>
          </div>

          {!loading && candidates.length > 0 && (
            <div className="candidate-filter-toolbar">
              {isSearchOpen ? (
                <form className="candidate-filter-form" onSubmit={submitSearch}>
                  <div className="candidate-filter-fields">
                    {SEARCH_COLUMNS.map(({ key, label }) => (
                      <div className="candidate-filter-field" key={key}>
                        <label className="visually-hidden" htmlFor={`candidate-filter-${key}`}>
                          Search {label}
                        </label>
                        <input
                          id={`candidate-filter-${key}`}
                          name={key}
                          type="search"
                          value={filters[key]}
                          onChange={updateFilter}
                          placeholder={`Search ${label}...`}
                        />
                      </div>
                    ))}
                  </div>
                  <div className="candidate-filter-actions">
                    <button className="primary-button" type="submit">Search</button>
                    <button className="secondary-button" type="button" onClick={cancelSearch}>
                      Cancel
                    </button>
                  </div>
                </form>
              ) : (
                <button
                  className="search-icon-button"
                  type="button"
                  aria-label="Show candidate search fields"
                  onClick={() => setIsSearchOpen(true)}
                >
                  <svg aria-hidden="true" viewBox="0 0 20 20" focusable="false">
                    <circle cx="8.5" cy="8.5" r="5.5" />
                    <path d="m13 13 4 4" />
                  </svg>
                </button>
              )}
            </div>
          )}

          {loading ? (
            <div className="empty-state loading-state" role="status" aria-live="polite">
              <span className="loading-spinner" aria-hidden="true" />
              <span>Loading candidates…</span>
            </div>
          ) : candidates.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon" aria-hidden="true">◎</div>
              <h3>No candidates yet</h3>
              <p>Create your first candidate using the form.</p>
            </div>
          ) : filteredCandidates.length === 0 ? (
            <div className="empty-state" role="status">
              <h3>No matching candidates</h3>
              <p>Try another candidate field or ID.</p>
              <button
                className="clear-search-button"
                type="button"
                onClick={() => {
                  setFilters(EMPTY_FILTERS)
                  setAppliedFilters(EMPTY_FILTERS)
                  setPage(1)
                }}
              >
                Clear search
              </button>
            </div>
          ) : (
            <>
              <div className="candidate-list">
                <div className="candidate-list-header">
                  <span>Candidate ID</span>
                  <span>Candidate</span>
                  <span>Status</span>
                  <span>Email</span>
                  <span>Location</span>
                  <span>Phone</span>
                  <span>Action</span>
                </div>
                {visibleCandidates.map((candidate) => (
                  <article className="candidate-row" key={candidate.id}>
                    <div className="candidate-id">#{candidate.id}</div>
                    <div className="candidate-identity">
                      <div className="candidate-details">
                        <h3>{candidate.firstName} {candidate.lastName}</h3>
                      </div>
                    </div>
                    <div className="candidate-cell">
                      <span className="candidate-status">{candidate.status}</span>
                    </div>
                    <div className="candidate-cell candidate-email">{candidate.email}</div>
                    <div className="candidate-cell">{candidate.location}</div>
                    <div className="candidate-cell">{candidate.phone}</div>
                    <div className="row-actions">
                      <button
                        className="action-button icon-action-button"
                        type="button"
                        onClick={() => startEditing(candidate)}
                        aria-label={`Edit ${candidate.firstName} ${candidate.lastName}`}
                        title="Edit"
                      >
                        <svg aria-hidden="true" viewBox="0 0 20 20" focusable="false">
                          <path d="M4 13.5V16h2.5L16 6.5 13.5 4 4 13.5Z" />
                          <path d="m12.5 5 2.5 2.5" />
                        </svg>
                      </button>
                      <button
                        className="action-button icon-action-button delete-action"
                        type="button"
                        onClick={() => deleteCandidate(candidate)}
                        aria-label={`Delete ${candidate.firstName} ${candidate.lastName}`}
                        title="Delete"
                      >
                        <svg aria-hidden="true" viewBox="0 0 20 20" focusable="false">
                          <path d="M3.5 5.5h13m-11.5 0 .7 11h8.6l.7-11M7.5 5.5V3.8h5v1.7m-4 3v5m3-5v5" />
                        </svg>
                      </button>
                      <button
                        className="action-button icon-action-button view-more-button"
                        type="button"
                        onClick={() => setViewingCandidate(candidate)}
                        aria-label={`View more details for ${candidate.firstName} ${candidate.lastName}`}
                        title="View more"
                      >
                        <svg aria-hidden="true" viewBox="0 0 20 20" focusable="false">
                          <path d="M2.5 10s2.7-4.5 7.5-4.5 7.5 4.5 7.5 4.5-2.7 4.5-7.5 4.5-7.5-4.5-7.5-4.5Z" />
                          <circle cx="10" cy="10" r="2" />
                        </svg>
                      </button>
                    </div>
                  </article>
                ))}
              </div>
              {pageCount > 1 && (
                <nav className="candidate-pagination" aria-label="Candidate pages">
                  <div className="candidate-pagination-controls">
                    <button
                      className="pagination-button pagination-previous"
                      type="button"
                      disabled={currentPage === 1}
                      onClick={() => setPage(currentPage - 1)}
                    >
                      Previous
                    </button>
                    {pageItems.map((item) => (
                      typeof item === 'number' ? (
                        <button
                          className="pagination-button pagination-page"
                          type="button"
                          key={`page-${item}`}
                          aria-label={`Page ${item}`}
                          aria-current={currentPage === item ? 'page' : undefined}
                          onClick={() => setPage(item)}
                        >
                          {item.toLocaleString()}
                        </button>
                      ) : (
                        <span
                          className="pagination-ellipsis"
                          key={item}
                          aria-hidden="true"
                        >
                          …
                        </span>
                      )
                    ))}
                    <button
                      className="pagination-button"
                      type="button"
                      disabled={currentPage === pageCount}
                      onClick={() => setPage(currentPage + 1)}
                    >
                      Next
                    </button>
                    <span className="pagination-page-status" aria-live="polite">
                      Page {currentPage.toLocaleString()} of {pageCount.toLocaleString()}
                    </span>
                  </div>
                </nav>
              )}
            </>
          )}
      </section>

      {isFormOpen && (
        <CandidateFormModal
          editingId={editingId}
          form={form}
          statusOptions={STATUS_OPTIONS}
          formError={formError}
          saving={saving}
          onChange={updateField}
          onClose={closeForm}
          onDismissError={() => setFormError('')}
          onSubmit={submitCandidate}
        />
      )}
      {viewingCandidate && (
        <CandidateDetailsModal
          candidate={viewingCandidate}
          onClose={() => setViewingCandidate(null)}
        />
      )}
    </main>
  )
}
