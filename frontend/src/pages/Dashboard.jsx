import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getDashboard } from '../api/skillRadarApi'
import SkillRadarChart from '../components/SkillRadarChart'
import SkillBars from '../components/SkillBars'
import JobRoleCards from '../components/JobRoleCards'
import LanguageChart from '../components/LanguageChart'
import Loader from '../components/Loader'

export default function Dashboard() {
  const { username } = useParams()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    getDashboard(username)
      .then(res => setData(res.data))
      .catch(err => setError(err.response?.data?.error || 'Failed to load dashboard.'))
      .finally(() => setLoading(false))
  }, [username])

  if (loading) return <Loader />

  if (error) return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 16 }}>
      <div className="error-box">⚠️ {error}</div>
      <Link to="/" className="btn-back">← Back to Search</Link>
    </div>
  )

  const { profile, analysis, repositories } = data
  const topRepos = [...(repositories || [])].sort((a, b) => b.stars - a.stars).slice(0, 5)

  return (
    <>
      {/* Navbar */}
      <nav className="navbar">
        <a href="/" className="navbar-logo">
          <svg width="28" height="28" viewBox="0 0 32 32" fill="none">
            <circle cx="16" cy="16" r="14" stroke="#6366f1" strokeWidth="2"/>
            <circle cx="16" cy="16" r="8" stroke="#6366f1" strokeWidth="1" strokeDasharray="3 2"/>
            <circle cx="16" cy="16" r="3" fill="#6366f1"/>
          </svg>
          Skill<span className="logo-dot">Radar</span>
        </a>
        <a href={profile.profileUrl} target="_blank" rel="noreferrer"
          style={{ fontSize: '0.8rem', color: 'var(--accent-light)', fontFamily: 'var(--font-mono)', textDecoration: 'none' }}>
          @{profile.username} ↗
        </a>
      </nav>

      <main className="dashboard">
        <Link to="/" className="btn-back">← New Analysis</Link>

        {/* Header */}
        <div className="dashboard-header">
          <img className="avatar" src={profile.avatarUrl} alt={profile.name} />
          <div className="user-info">
            <h1>{profile.name || profile.username}</h1>
            <div className="username">@{profile.username}</div>
            {profile.bio && <div className="user-bio">{profile.bio}</div>}
            <div className="user-meta">
              {profile.location && <span className="meta-item">📍 {profile.location}</span>}
              <span className="meta-item">👥 <span className="meta-value">{profile.followers}</span> followers</span>
              <span className="meta-item">📦 <span className="meta-value">{profile.publicRepos}</span> repos</span>
              {profile.company && <span className="meta-item">🏢 {profile.company}</span>}
            </div>
          </div>
          <div className="overall-badge">
            <div className="overall-label">OVERALL SCORE</div>
            <div className="overall-score">{analysis.overallScore}</div>
          </div>
        </div>

        {/* Stats Row */}
        <div className="stats-row">
          <div className="stat-card">
            <div className="stat-value">{analysis.totalRepos}</div>
            <div className="stat-label">Repositories</div>
          </div>
          <div className="stat-card">
            <div className="stat-value">{analysis.totalStars}</div>
            <div className="stat-label">Total Stars</div>
          </div>
          <div className="stat-card">
            <div className="stat-value">{analysis.totalCommits}</div>
            <div className="stat-label">Est. Commits</div>
          </div>
          <div className="stat-card">
            <div className="stat-value">{analysis.activeReposLast6Months}</div>
            <div className="stat-label">Active (6 mo)</div>
          </div>
        </div>

        {/* Main Grid */}
        <div className="dashboard-grid">

          {/* Radar Chart */}
          <div className="card">
            <div className="card-title"><span className="dot" />Skill Radar</div>
            <SkillRadarChart analysis={analysis} />
          </div>

          {/* Skill Bars */}
          <div className="card">
            <div className="card-title"><span className="dot" />Skill Breakdown</div>
            <SkillBars analysis={analysis} />
          </div>

          {/* Job Roles — full width */}
          <div className="card card-full">
            <div className="card-title"><span className="dot" />Job Role Compatibility</div>
            <JobRoleCards matches={analysis.jobRoleMatches || []} />
          </div>

          {/* Language Distribution */}
          <div className="card">
            <div className="card-title"><span className="dot" />Language Distribution</div>
            <LanguageChart distribution={analysis.languageDistribution} />
            <div className="lang-tags" style={{ marginTop: 16 }}>
              {(analysis.topLanguages || []).map(lang => (
                <span key={lang} className="lang-tag">{lang}</span>
              ))}
            </div>
          </div>

          {/* Strengths & Weaknesses */}
          <div className="card">
            <div className="card-title"><span className="dot" />Strengths & Weaknesses</div>
            <div style={{ marginBottom: 12 }}>
              {(analysis.strengths || []).map((s, i) => (
                <div key={i} className="strength-item">
                  <span className="strength-icon">✓</span> {s}
                </div>
              ))}
            </div>
            {(analysis.weaknesses || []).map((w, i) => (
              <div key={i} className="weakness-item">
                <span className="weakness-icon">✗</span> {w}
              </div>
            ))}
          </div>

          {/* Recommendations — full width */}
          <div className="card card-full">
            <div className="card-title"><span className="dot" />Personalized Recommendations</div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: 8 }}>
              {(analysis.recommendations || []).map((r, i) => (
                <div key={i} className="rec-item">
                  <span className="rec-icon">→</span> {r}
                </div>
              ))}
            </div>
          </div>

          {/* Top Repos */}
          <div className="card card-full">
            <div className="card-title"><span className="dot" />Top Repositories</div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(260px, 1fr))', gap: 12 }}>
              {topRepos.map(repo => (
                <a
                  key={repo.id}
                  href={repo.repoUrl}
                  target="_blank"
                  rel="noreferrer"
                  style={{ textDecoration: 'none' }}
                >
                  <div style={{
                    background: 'rgba(255,255,255,0.03)', border: '1px solid var(--border)',
                    borderRadius: 10, padding: 16, transition: 'border-color 0.3s',
                    cursor: 'pointer'
                  }}
                    onMouseEnter={e => e.currentTarget.style.borderColor = 'rgba(99,102,241,0.4)'}
                    onMouseLeave={e => e.currentTarget.style.borderColor = 'rgba(99,102,241,0.15)'}
                  >
                    <div style={{ fontWeight: 600, marginBottom: 6, color: 'var(--accent-light)', fontFamily: 'var(--font-mono)', fontSize: '0.875rem' }}>
                      📁 {repo.repoName}
                    </div>
                    {repo.description && (
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: 10, lineHeight: 1.5 }}>
                        {repo.description.slice(0, 80)}{repo.description.length > 80 ? '…' : ''}
                      </div>
                    )}
                    <div style={{ display: 'flex', gap: 12, fontSize: '0.75rem', color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>
                      {repo.language && <span>🔵 {repo.language}</span>}
                      <span>⭐ {repo.stars}</span>
                      <span>🍴 {repo.forks}</span>
                    </div>
                  </div>
                </a>
              ))}
            </div>
          </div>

        </div>

        {/* Footer */}
        <div style={{ textAlign: 'center', marginTop: 40, color: 'var(--text-muted)', fontSize: '0.75rem', fontFamily: 'var(--font-mono)' }}>
          Analysis generated at {new Date(analysis.analyzedAt).toLocaleString()} · SkillRadar Platform
        </div>
      </main>
    </>
  )
}
