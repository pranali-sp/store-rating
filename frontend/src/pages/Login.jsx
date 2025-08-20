import React, { useState } from 'react'
import { post } from '../api'

export default function Login({onLogin}){
  const [email, setEmail] = useState('admin@demo.com')
  const [password, setPassword] = useState('Admin@123')
  const [error, setError] = useState('')
  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try{
      const data = await post('/api/auth/login', {email, password})
      onLogin(data)
      window.location.href = '/'
    }catch(err){ setError('Invalid credentials') }
  }
  return (
    <div className="card">
      <h2>Login</h2>
      {error && <div style={{color:'crimson'}}>{error}</div>}
      <form className="grid" onSubmit={submit}>
        <input placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} />
        <input type="password" placeholder="Password" value={password} onChange={e=>setPassword(e.target.value)} />
        <button>Login</button>
      </form>
    </div>
  )
}
