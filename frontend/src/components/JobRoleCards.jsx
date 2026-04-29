export default function JobRoleCards({ matches }) {
  return (
    <div className="job-roles-grid">
      {matches.map((job, i) => (
        <div key={job.roleName} className={`job-card ${i === 0 ? 'top' : ''}`}>
          {i === 0 && (
            <div style={{ fontSize: '0.7rem', color: 'var(--accent-light)', fontFamily: 'var(--font-mono)', marginBottom: 4 }}>
              ★ Best Match
            </div>
          )}
          <div className="job-title">{job.roleName}</div>
          <div className="job-match">{job.matchPercentage}%</div>
          <div className={`job-fit fit-${job.fitLevel?.toLowerCase()}`}>{job.fitLevel}</div>
          {job.missingSkills?.length > 0 && (
            <div className="job-missing">
              {job.missingSkills.map(skill => (
                <span key={skill} className="missing-tag">{skill}</span>
              ))}
            </div>
          )}
        </div>
      ))}
    </div>
  )
}
