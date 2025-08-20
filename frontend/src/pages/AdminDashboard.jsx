import React, { useEffect, useMemo, useState } from 'react'
import { get, post } from '../api'

function SortableHeader({label, field, sort, setSort}){
  const dir = sort.field===field? (sort.asc?'↑':'↓') : ''
  return <button onClick={()=>setSort({field, asc: sort.field===field? !sort.asc : true})}>{label} {dir}</button>
}

export default function AdminDashboard(){
  const [stats, setStats] = useState({})
  const [users, setUsers] = useState([])
  const [stores, setStores] = useState([])
  const [q, setQ] = useState('')
  const [sort, setSort] = useState({field:'name', asc:true})

  const [newUser, setNewUser] = useState({name:'', email:'', address:'', password:'Admin@123', role:'USER'})
  const [newStore, setNewStore] = useState({name:'', address:'', ownerId:''})

  async function load(){
    setStats(await get('/api/admin/dashboard'))
    setUsers(await get(`/api/admin/users${q?`?q=${encodeURIComponent(q)}`:''}`))
    setStores(await get('/api/admin/stores'))
  }
  useEffect(()=>{ load() }, [q])

  const sortedUsers = useMemo(()=>{
    const copy = [...users]
    copy.sort((a,b)=>{
      const fa = (a[sort.field]??'').toString().toLowerCase()
      const fb = (b[sort.field]??'').toString().toLowerCase()
      return sort.asc ? fa.localeCompare(fb) : fb.localeCompare(fa)
    })
    return copy
  }, [users, sort])

  const createUser = async (e) => {
    e.preventDefault()
    await post('/api/admin/users', {...newUser, ownerId: undefined})
    setNewUser({name:'', email:'', address:'', password:'Admin@123', role:'USER'})
    load()
  }

  const createStore = async (e) => {
    e.preventDefault()
    await post('/api/admin/stores', {...newStore, ownerId: newStore.ownerId? Number(newStore.ownerId) : null})
    setNewStore({name:'', address:'', ownerId:''})
    load()
  }

  return (
    <div className="grid">
      <div className="card">
        <h2>Admin Dashboard</h2>
        <div className="flex" style={{gap:20}}>
          <div>Total Users: <b>{stats.totalUsers}</b></div>
          <div>Total Stores: <b>{stats.totalStores}</b></div>
          <div>Total Ratings: <b>{stats.totalRatings}</b></div>
        </div>
      </div>

      <div className="card">
        <div className="flex justify-between">
          <h3>Users</h3>
          <input placeholder="Filter by Name/Email/Address/Role" value={q} onChange={e=>setQ(e.target.value)} />
        </div>
        <table className="table">
          <thead>
          <tr>
            <th><SortableHeader label="Name" field="name" sort={sort} setSort={setSort}/></th>
            <th><SortableHeader label="Email" field="email" sort={sort} setSort={setSort}/></th>
            <th>Address</th>
            <th><SortableHeader label="Role" field="role" sort={sort} setSort={setSort}/></th>
            <th>Owner Rating</th>
          </tr>
          </thead>
          <tbody>
          {sortedUsers.map(u=>(
            <tr key={u.id}>
              <td>{u.name}</td>
              <td>{u.email}</td>
              <td>{u.address}</td>
              <td>{u.role}</td>
              <td>{u.ownerRating? Number(u.ownerRating).toFixed(2) : '-'}</td>
            </tr>
          ))}
          </tbody>
        </table>

        <h4 className="mt-4">Add User</h4>
        <form className="grid grid-2" onSubmit={createUser}>
          <input placeholder="Name (20-60)" value={newUser.name} onChange={e=>setNewUser({...newUser, name:e.target.value})}/>
          <input placeholder="Email" value={newUser.email} onChange={e=>setNewUser({...newUser, email:e.target.value})}/>
          <input placeholder="Address (<=400)" value={newUser.address} onChange={e=>setNewUser({...newUser, address:e.target.value})}/>
          <input placeholder="Temp Password" value={newUser.password} onChange={e=>setNewUser({...newUser, password:e.target.value})}/>
          <select value={newUser.role} onChange={e=>setNewUser({...newUser, role:e.target.value})}>
            <option>USER</option>
            <option>ADMIN</option>
            <option>OWNER</option>
          </select>
          <button>Create</button>
        </form>
      </div>

      <div className="card">
        <h3>Stores</h3>
        <table className="table">
          <thead>
          <tr><th>Name</th><th>Address</th><th>OwnerId</th></tr>
          </thead>
          <tbody>
          {stores.map(s=>(<tr key={s.id}><td>{s.name}</td><td>{s.address}</td><td>{s.owner? s.owner.id : '-'}</td></tr>))}
          </tbody>
        </table>

        <h4 className="mt-4">Add Store</h4>
        <form className="grid grid-2" onSubmit={createStore}>
          <input placeholder="Store Name" value={newStore.name} onChange={e=>setNewStore({...newStore, name:e.target.value})}/>
          <input placeholder="Address" value={newStore.address} onChange={e=>setNewStore({...newStore, address:e.target.value})}/>
          <input placeholder="Owner User ID (optional, must be OWNER)" value={newStore.ownerId} onChange={e=>setNewStore({...newStore, ownerId:e.target.value})}/>
          <button>Add</button>
        </form>
      </div>
    </div>
  )
}
