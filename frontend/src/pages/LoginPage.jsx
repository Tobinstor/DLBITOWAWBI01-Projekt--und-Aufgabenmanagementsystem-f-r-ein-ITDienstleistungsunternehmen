import { useState } from 'react'
import { Alert, Box, Button, Paper, TextField, Typography } from '@mui/material'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      await login(username, password)
      navigate('/')
    } catch {
      setError('Anmeldung fehlgeschlagen. Bitte Zugangsdaten prüfen.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <Box sx={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', bgcolor: '#eceff1' }}>
      <Paper component="form" onSubmit={handleSubmit} sx={{ p: 4, width: 380 }}>
        <Typography variant="h5" align="center" sx={{ fontWeight: 'bold', mb: 1 }}>
          ▣ ProjektManager
        </Typography>
        <Typography align="center" color="text.secondary" sx={{ mb: 3 }}>
          Bitte melde dich an
        </Typography>
        <TextField label="Benutzername" fullWidth required autoFocus sx={{ mb: 2 }}
          value={username} onChange={(e) => setUsername(e.target.value)} />
        <TextField label="Passwort" type="password" fullWidth required sx={{ mb: 2 }}
          value={password} onChange={(e) => setPassword(e.target.value)} />
        {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
        <Button type="submit" variant="contained" size="large" fullWidth disabled={busy}>
          {busy ? 'Anmelden…' : 'Anmelden'}
        </Button>
      </Paper>
    </Box>
  )
}