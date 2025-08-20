import React, { useState } from 'react'
import { post } from '../api'

export default function Signup({onLogin}){
  const [form, setForm] = useState({name:'', email:'', address:'', password:''})
  const [error, setError] = useState('')
  const change = e => setForm({...form, [e.target.name]: e.target.value})
  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try{
      // simple frontend validation
      if(form.name.length < 20 || form.name.length > 60) throw new Error('Name must be 20-60 chars')
      if(form.address.length > 400) throw new Error('Address max 400 chars')
      if(!/[A-Z]/.test(form.password) || !/[^a-zA-Z0-9]/.test(form.password) || form.password.length<8 || form.password.length>16)
        throw new Error('Password must be 8-16, include uppercase & special char')
      const data = await post('/api/auth/signup', form)
      onLogin(data)
      window.location.href = '/'
    }catch(err){ setError(err.message) }
  }
  return (
    <div className="card">
      <h2>Signup</h2>
      {error && <div style={{color:'crimson'}}>{error}</div>}
      <form className="grid" onSubmit={submit}>
        <input name="name" placeholder="Full Name (20-60)" value={form.name} onChange={change} />
        <input name="email" placeholder="Email" value={form.email} onChange={change} />
        <input name="address" placeholder="Address (<=400)" value={form.address} onChange={change} />
        <input name="password" type="password" placeholder="Password" value={form.password} onChange={change} />
        <button>Create Account</button>
      </form>
    </div>
  )
}
