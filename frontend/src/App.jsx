import React from 'react'
import { Routes, Route, Link, Navigate, useNavigate } from 'react-router-dom'
import Login from './pages/Login.jsx'
import Signup from './pages/Signup.jsx'
import Stores from './pages/Stores.jsx'
import AdminDashboard from './pages/AdminDashboard.jsx'
import OwnerDashboard from './pages/OwnerDashboard.jsx'

const auth = {
  get token(){ return localStorage.getItem('token') },
  get role(){ return localStorage.getItem('role') },
  get userId(){ return localStorage.getItem('userId') },
  set(data){ localStorage.setItem('token', data.token); localStorage.setItem('role', data.role); localStorage.setItem('userId', data.userId); localStorage.setItem('name', data.name) },
  clear(){ localStorage.clear() }
}

function Nav(){
  const navigate = useNavigate()
  const loggedIn = !!auth.token
  const role = auth.role
  return (
    <div className="card flex justify-between">
      <div className="flex" style={{gap:16}}>
        <Link to="/">Stores</Link>
        {role === 'ADMIN' && <Link to="/admin">Admin</Link>}
        {role === 'OWNER' && <Link to="/owner">Owner</Link>}
      </div>
      <div className="flex" style={{gap:8}}>
        {!loggedIn && <><Link to="/login">Login</Link><Link to="/signup">Signup</Link></>}
        {loggedIn && <>
          <span>Hi, {localStorage.getItem('name')}</span>
          <button onClick={()=>{auth.clear(); navigate('/')}}>Logout</button>
        </>}
      </div>
    </div>
  )
}

export default function App(){
  return (
    <div className="container">
      <Nav/>
      <Routes>
        <Route path="/" element={<Stores/>} />
        <Route path="/login" element={<Login onLogin={auth.set}/>} />
        <Route path="/signup" element={<Signup onLogin={auth.set}/>} />
        <Route path="/admin" element={auth.role==='ADMIN'? <AdminDashboard/> : <Navigate to="/login" />} />
        <Route path="/owner" element={auth.role==='OWNER'? <OwnerDashboard/> : <Navigate to="/login" />} />
      </Routes>
    </div>
  )
}
