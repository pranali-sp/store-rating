const API = import.meta.env.VITE_API || 'http://localhost:8080'
function authHeaders(){
  const h = {'Content-Type':'application/json'}
  const t = localStorage.getItem('token')
  if (t) h['Authorization'] = 'Bearer ' + t
  const uid = localStorage.getItem('userId')
  if (uid) h['X-User-Id'] = uid
  return h
}
export async function post(path, body){
  const res = await fetch(API+path, {method:'POST', headers:authHeaders(), body: JSON.stringify(body)})
  if(!res.ok) throw new Error(await res.text())
  return res.status===204? null : res.json()
}
export async function get(path){
  const res = await fetch(API+path, {headers:authHeaders()})
  if(!res.ok) throw new Error(await res.text())
  return res.json()
}
