import { useEffect, useState } from 'react'

function App() {
  const [message, setMessage] = useState('loading...')

  useEffect(() => {
    fetch('/api/hello')
      .then(r => r.json())
      .then(d => setMessage(d.message))
      .catch(e => setMessage('Error: ' + e.message))
  }, [])

  return (
    <div>
      <h1>LabFlow</h1>
      <p>{message}</p>
    </div>
  )
}

export default App
