import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { analyzeUser } from '../api/skillRadarApi'
import Loader from '../components/Loader'

const FEATURES = [
  { icon: '🔍', title: 'GitHub Analysis', desc: 'Deep-dive into your repos, languages, commits, and contribution patterns.' },
  { icon: '📡', title: 'Skill Radar Chart', desc: 'Visual spider chart mapping Frontend, Backend, DevOps, Database & DSA scores.' },
  { icon: '💼', title: 'Job Role Matching', desc: 'See how well you match Frontend Dev, Backend Dev, Full Stack, DevOps & more.' },
  { icon: '🧠', title: 'Smart Insights', desc: 'AI-powered strengths, weaknesses, and personalized improvement roadmap.' },
]

export default function LandingPage() {
  const [username, setUsername] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const handleAnalyze = async (e) => {
    e.preventDefault()
    let trimmed = username.trim()
    if (trimmed.includes('github.com/')) {
      trimmed = trimmed.split('github.com/')[1].split('/')[0]
    }
    if (!trimmed) return
    setError('')
    setLoading(true)
    try {
      await analyzeUser(trimmed)
      navigate(`/dashboard/${trimmed}`)
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to analyze. Check the username and try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      {loading && <Loader />}

      {/* Navbar */}
      <nav className="navbar">
        <a href="/" className="navbar-logo">
          <svg className="logo-icon" viewBox="0 0 32 32" fill="none">
            <circle cx="16" cy="16" r="14" stroke="#6366f1" strokeWidth="2"/>
            <circle cx="16" cy="16" r="8" stroke="#6366f1" strokeWidth="1" strokeDasharray="3 2"/>
            <circle cx="16" cy="16" r="3" fill="#6366f1"/>
            <line x1="16" y1="2" x2="16" y2="30" stroke="#6366f1" strokeWidth="0.5" opacity="0.4"/>
            <line x1="2" y1="16" x2="30" y2="16" stroke="#6366f1" strokeWidth="0.5" opacity="0.4"/>
          </svg>
          Skill<span className="logo-dot">Radar</span>
        </a>
        <span className="navbar-badge">v1.0 BETA</span>
      </nav>

      {/* Hero */}
      <section className="hero">
        <div className="hero-bg" />
        <div className="hero-grid" />
        <div className="hero-content">
          <div className="hero-badge">
            <span className="badge-dot" />
            Powered by GitHub API + Smart Analysis Engine
          </div>
          <h1 className="hero-title">
            Decode Your<br /><span>Developer DNA</span>
          </h1>
          <p className="hero-sub">
            Enter your GitHub username and get an instant visual skill radar — covering 
            Frontend, Backend, DevOps, DSA, and more, with personalized career insights.
          </p>

          <form onSubmit={handleAnalyze} className="search-wrapper">
            <div className="search-box">
              <span className="search-icon">⌬</span>
              <input
                id="github-username-input"
                className="search-input"
                type="text"
                placeholder="Enter GitHub username..."
                value={username}
                onChange={e => setUsername(e.target.value)}
                autoFocus
              />
            </div>
            <button
              id="analyze-btn"
              type="submit"
              className="btn-primary"
              disabled={loading || !username.trim()}
            >
              {loading ? 'Scanning...' : 'Analyze →'}
            </button>
          </form>

          {error && (
            <div className="error-box" style={{ margin: '16px auto 0', textAlign: 'left' }}>
              <span>⚠️</span> {error}
            </div>
          )}

          <p style={{ marginTop: 16, fontSize: '0.8rem', color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>
            Try: torvalds · gaearon · sindresorhus
          </p>
        </div>
      </section>

      {/* Features */}
      <section className="features">
        <h2 className="section-title">What We Analyze</h2>
        <p className="section-sub">A comprehensive intelligence platform for developer self-discovery</p>
        <div className="features-grid">
          {FEATURES.map(f => (
            <div key={f.title} className="feature-card animate-in">
              <div className="feature-icon">{f.icon}</div>
              <h3>{f.title}</h3>
              <p>{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      <footer style={{ textAlign:'center', padding:'40px 24px', color:'var(--text-muted)', fontSize:'0.8rem', fontFamily:'var(--font-mono)', borderTop:'1px solid var(--border)' }}>
        SkillRadar Platform © 2026 · Built with React + Spring Boot + MongoDB
      </footer>
    </>
  )
}
