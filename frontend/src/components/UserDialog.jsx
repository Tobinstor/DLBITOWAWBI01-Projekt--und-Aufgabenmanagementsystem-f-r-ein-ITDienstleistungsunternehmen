import { useState } from 'react'
import {
  Alert, Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, TextField,
} from '@mui/material'
import { api } from '../api'
import { ROLE_LABELS } from '../labels'

export default function UserDialog({ onClose, onSaved }) {
  const [username, setUsername] = useState('')
  const [fullName, setFullName] = useState('')
  const [password, setPassword] = useState('')
  const [role, setRole] = useState('EMPLOYEE')
  const [fieldErrors, setFieldErrors] = useState({})
  const [message, setMessage] = useState('')

  async function save() {
    setFieldErrors({})
    setMessage('')
    try {
      await api('/users', { method: 'POST', body: { username, fullName, password, role } })
      onSaved()
    } catch (e) {
      setFieldErrors(e.fieldErrors || {})
      if (Object.keys(e.fieldErrors || {}).length === 0) setMessage(e.message)
    }
  }

  return (
    <Dialog open onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle>Benutzer anlegen</DialogTitle>
      <DialogContent>
        {message && <Alert severity="error" sx={{ mb: 2 }}>{message}</Alert>}
        <TextField label="Benutzername *" fullWidth margin="normal" value={username}
          onChange={(e) => setUsername(e.target.value)}
          error={Boolean(fieldErrors.username)} helperText={fieldErrors.username} />
        <TextField label="Name *" fullWidth margin="normal" value={fullName}
          onChange={(e) => setFullName(e.target.value)}
          error={Boolean(fieldErrors.fullName)} helperText={fieldErrors.fullName} />
        <TextField label="Passwort *" type="password" fullWidth margin="normal" value={password}
          onChange={(e) => setPassword(e.target.value)}
          error={Boolean(fieldErrors.password)} helperText={fieldErrors.password} />
        <TextField select label="Rolle *" fullWidth margin="normal" value={role}
          onChange={(e) => setRole(e.target.value)}>
          {Object.entries(ROLE_LABELS).map(([value, label]) => (
            <MenuItem key={value} value={value}>{label}</MenuItem>
          ))}
        </TextField>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Abbrechen</Button>
        <Button variant="contained" onClick={save}>Speichern</Button>
      </DialogActions>
    </Dialog>
  )
}