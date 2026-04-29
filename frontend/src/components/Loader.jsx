export default function Loader() {
  const steps = [
    'Connecting to GitHub API...',
    'Fetching repositories & languages...',
    'Running skill analysis engine...',
    'Matching job roles...',
    'Generating insights...',
  ]
  return (
    <div className="loader-overlay">
      <div className="radar-anim" />
      <div>
        <div className="loader-text">Analyzing Developer Profile</div>
        <div className="loader-steps">
          {steps.map((s, i) => (
            <div key={i} className="loader-step" style={{ animationDelay: `${i * 0.3}s`, animation: 'slideIn 0.5s ease both' }}>
              <span className="step-dot" style={{ animationDelay: `${i * 0.4}s` }} />
              {s}
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
