import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer, Cell
} from 'recharts'

const COLORS = ['#6366f1','#22d3ee','#a855f7','#10b981','#f59e0b','#f97316','#ef4444','#ec4899']

export default function LanguageChart({ distribution }) {
  const data = Object.entries(distribution || {})
    .slice(0, 10)
    .map(([lang, count]) => ({ lang, count }))

  if (!data.length) return <div style={{ color: 'var(--text-muted)', padding: 20 }}>No language data</div>

  return (
    <ResponsiveContainer width="100%" height={220}>
      <BarChart data={data} margin={{ top: 0, right: 0, bottom: 0, left: -20 }}>
        <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.05)" />
        <XAxis dataKey="lang" tick={{ fill: '#94a3b8', fontSize: 11, fontFamily: 'var(--font-mono)' }} />
        <YAxis tick={{ fill: '#64748b', fontSize: 11 }} />
        <Tooltip
          contentStyle={{ background: '#111827', border: '1px solid rgba(99,102,241,0.4)', borderRadius: 8, color: '#f1f5f9' }}
          labelStyle={{ color: '#818cf8', fontFamily: 'var(--font-mono)' }}
        />
        <Bar dataKey="count" radius={[4, 4, 0, 0]}>
          {data.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
        </Bar>
      </BarChart>
    </ResponsiveContainer>
  )
}
