import React, { useEffect, useState } from 'react'
import { get, post } from '../api'

export default function Stores(){
  const [q, setQ] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState({content:[], totalPages:0})
  const [sortAsc, setSortAsc] = useState(true)

  async function load(){
    const res = await get(`/api/stores?q=${encodeURIComponent(q)}&page=${page}&size=10`)
    setData(res)
  }
  useEffect(()=>{ load() }, [q, page])

  const submitRating = async (storeId, value) => {
    if(!localStorage.getItem('token')) { alert('Login required'); return }
    await post(`/api/ratings/${storeId}`, {value})
    load()
  }

  const sorted = [...data.content].sort((a,b)=> sortAsc ? a.name.localeCompare(b.name) : b.name.localeCompare(a.name))

  return (
    <div className="card">
      <div className="flex justify-between">
        <h2>Stores</h2>
        <div className="flex">
          <input placeholder="Search by name/address" value={q} onChange={e=>{setPage(0); setQ(e.target.value)}} />
        </div>
      </div>
      <table className="table">
        <thead>
          <tr>
            <th><button onClick={()=>setSortAsc(!sortAsc)}>Store Name {sortAsc?'↑':'↓'}</button></th>
            <th>Address</th>
            <th>Overall Rating</th>
            <th>Your Rating</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {sorted.map(s => (
            <tr key={s.id}>
              <td>{s.name}</td>
              <td>{s.address}</td>
              <td>{s.overallRating?.toFixed(2)}</td>
              <td>{s.userRating ?? '-'}</td>
              <td>
                <select defaultValue={s.userRating || ''} onChange={e=>submitRating(s.id, Number(e.target.value))}>
                  <option value="" disabled>{s.userRating? 'Update' : 'Rate'}</option>
                  {[1,2,3,4,5].map(n => <option key={n} value={n}>{n}</option>)}
                </select>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <div className="flex justify-between mt-4">
        <button disabled={page===0} onClick={()=>setPage(x=>x-1)}>Prev</button>
        <span>Page {page+1} / {data.totalPages}</span>
        <button disabled={page+1>=data.totalPages} onClick={()=>setPage(x=>x+1)}>Next</button>
      </div>
    </div>
  )
}
