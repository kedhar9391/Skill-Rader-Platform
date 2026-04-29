const ICONS = {
  Frontend: '🎨', Backend: '⚙️', DevOps: '🚀', Database: '🗄️', DSA: '🧠', Consistency: '📅'
}

function getBarClass(score) {
  if (score < 40) return 'weak'
  if (score < 65) return 'mid'
  return ''
}

export default function SkillBars({ analysis }) {
  const skills = [
    { name: 'Frontend', score: analysis.frontendScore },
    { name: 'Backend', score: analysis.backendScore },
    { name: 'DevOps', score: analysis.devopsScore },
    { name: 'Database', score: analysis.databaseScore },
    { name: 'DSA', score: analysis.dsaScore },
    { name: 'Consistency', score: analysis.consistencyScore },
  ]

  return (
    <div className="skill-bar-row">
      {skills.map(({ name, score }) => (
        <div key={name} className="skill-bar-item">
          <div className="skill-bar-label">
            <span className="skill-name">{ICONS[name]} {name}</span>
            <span className="skill-score">{score}/100</span>
          </div>
          <div className="skill-track">
            <div
              className={`skill-fill ${getBarClass(score)}`}
              style={{ width: `${score}%` }}
            />
          </div>
        </div>
      ))}
    </div>
  )
}
