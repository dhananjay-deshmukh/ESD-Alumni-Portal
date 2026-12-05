import { useFetch } from '../../hooks/useFetch';

// Formats "YYYY-MM-DD" → "Mon YYYY", or returns "Present" for null.
function fmtDate(d) {
  if (!d) return 'Present';
  const [y, m] = d.split('-');
  return `${'Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec'.split(' ')[+m - 1]} ${y}`;
}

// Modal overlay showing full profile detail for one alumnus — read-only view for admins.
export default function AlumniDetail({ alumniId, onClose }) {
  const { status, data, error } = useFetch(`/api/admin/alumni/${alumniId}`);

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h3>{status === 'ready' ? `${data.firstName} ${data.lastName}` : 'Alumni Details'}</h3>
          <button className="btn btn--sm btn--secondary" onClick={onClose}>Close</button>
        </div>

        {status === 'loading' && <p className="loading">Loading…</p>}
        {status === 'error'   && <p className="status error">{error.message}</p>}

        {status === 'ready' && (
          <>
            <div className="card-inner">
              <h4 className="detail-section-title">Identity &amp; Contact</h4>
              <dl className="info-grid">
                <dt>Roll Number</dt>    <dd>{data.rollNumber}</dd>
                <dt>Graduation Year</dt><dd>{data.graduationYear}</dd>
                <dt>Login Email</dt>    <dd>{data.email}</dd>
                <dt>Contact</dt>        <dd>{data.contactNumber || <span className="muted">—</span>}</dd>
                {data.secondaryEmail && (
                  <><dt>Secondary Email</dt><dd>{data.secondaryEmail}</dd></>
                )}
                {data.secondaryContactNumber && (
                  <><dt>Secondary Contact</dt><dd>{data.secondaryContactNumber}</dd></>
                )}
              </dl>
            </div>

            <div className="card-inner">
              <h4 className="detail-section-title">Education</h4>
              {data.educations.length === 0 ? (
                <p className="muted">No education records.</p>
              ) : (
                <div className="table-wrapper">
                  <table className="data-table">
                    <thead>
                      <tr><th>Degree</th><th>College</th><th>Years</th><th>Address</th></tr>
                    </thead>
                    <tbody>
                      {data.educations.map(e => (
                        <tr key={e.id}>
                          <td>{e.degree}</td>
                          <td>{e.collegeName}</td>
                          <td className="nowrap">{e.joiningYear} – {e.passingYear}</td>
                          <td>{e.address || <span className="muted">—</span>}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>

            <div className="card-inner">
              <h4 className="detail-section-title">Work History</h4>
              {data.organisations.length === 0 ? (
                <p className="muted">No work history.</p>
              ) : (
                <div className="stint-list">
                  {data.organisations.map(s => (
                    <div key={s.id} className="stint-card">
                      <div className="stint-info">
                        <h4>{s.organisationName}</h4>
                        <p>{s.position}</p>
                        <p className="stint-dates">{fmtDate(s.joiningDate)} – {fmtDate(s.leavingDate)}</p>
                      </div>
                      {s.current && <span className="badge badge--success">Current</span>}
                    </div>
                  ))}
                </div>
              )}
            </div>
          </>
        )}
      </div>
    </div>
  );
}
