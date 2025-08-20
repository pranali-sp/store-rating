import React, { useEffect, useState } from 'react'
import { get } from '../api'

export default function OwnerDashboard(){
  const [ratings, setRatings] = useState([])
  const [avg, setAvg] = useState(0)

  async function load(){
    setRatings(await get('/api/stores/owner/ratings'))
    setAvg(await get('/api/stores/owner/average'))
  }
  useEffect(()=>{ load() }, [])

  return (
    <div className="card">
      <h2>Owner Dashboard</h2>
      <div className="mt-2">Average Rating: <b>{(avg ?? 0).toFixed(2)}</b></div>
      <table className="table mt-4">
        <thead><tr><th>User</th><th>Rating</th></tr></thead>
        <tbody>
          {ratings.map(r=>(<tr key={r.id}><td>{r.user?.name}</td><td>{r.value}</td></tr>))}
        </tbody>
      </table>
    </div>
  )
}
