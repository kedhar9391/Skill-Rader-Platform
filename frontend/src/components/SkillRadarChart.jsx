import {
  RadarChart, Radar, PolarGrid, PolarAngleAxis, PolarRadiusAxis,
  ResponsiveContainer, Tooltip
} from 'recharts'

const CustomTooltip = ({ active, payload }) => {
  if (active && payload?.length) {
    return (
      <div style={{ background: '#111827', border: '1px solid rgba(99,102,241,0.4)', borderRadius: 8, padding: '8px 14px', fontSize: 13 }}>
        <div style={{ color: '#818cf8', fontFamily: 'var(--font-mono)' }}>{payload[0].payload.skill}</div>
        <div style={{ color: '#f1f5f9', fontWeight: 700, fontSize: 18 }}>{payload[0].value}</div>
      </div>
    )
  }
  return null
}

export default function SkillRadarChart({ analysis }) {
  const data = [
    { skill: 'Frontend', score: analysis.frontendScore },
    { skill: 'Backend', score: analysis.backendScore },
    { skill: 'DevOps', score: analysis.devopsScore },
    { skill: 'Database', score: analysis.databaseScore },
    { skill: 'DSA', score: analysis.dsaScore },
    { skill: 'Consistency', score: analysis.consistencyScore },
  ]

  return (
    <ResponsiveContainer width="100%" height={320}>
      <RadarChart data={data} margin={{ top: 10, right: 30, bottom: 10, left: 30 }}>
        <PolarGrid gridType="polygon" />
        <PolarAngleAxis dataKey="skill" tick={{ fill: '#94a3b8', fontSize: 12, fontFamily: 'var(--font-mono)' }} />
        <PolarRadiusAxis angle={90} domain={[0, 100]} tick={false} axisLine={false} />
        <Radar
          name="Skills"
          dataKey="score"
          stroke="#6366f1"
          fill="#6366f1"
          fillOpacity={0.25}
          strokeWidth={2}
          dot={{ fill: '#818cf8', r: 4 }}
          activeDot={{ fill: '#22d3ee', r: 6 }}
        />
        <Tooltip content={<CustomTooltip />} />
      </RadarChart>
    </ResponsiveContainer>
  )
}
