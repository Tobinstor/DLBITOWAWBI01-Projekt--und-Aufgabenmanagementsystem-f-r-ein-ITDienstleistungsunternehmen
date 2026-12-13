import { useEffect, useState } from 'react'
import {
  Alert, Button, Checkbox, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControlLabel, FormGroup, TextField, Typography,
} from '@mui/material'
import { api } from '../api'
import { useAuth } from '../AuthContext'

export default function ProjectDialog({ project, onClose, onSaved }) {
  const { user } = useAuth()
  const [name, setName] = useState(project?.name ?? '')
  const [description, setDescription] = useState(project?.description ?? '')
  const [selected, setSelected] = useState(project?.memberIds ?? [])
  const [candidates, setCandidates] = useState([])
  const [fieldErrors, setFieldErrors] = useState({})
  const [message, setMessage] = useState('')
  const managerId = project ? project.projectManagerId : user.id

  useEffect(() => {
    api('/users/directory')
      .then((list) => setCandidates(list.filter((u) => u.id !== managerId)))
      .catch((e) => setMessage(e.message))
  }, [managerId])

  function toggle(id) {
    setSelected((cur) => (cur.includes(id) ? cur.filter((x) => x !== id) : [...cur, id]))
  }

  async function save() {
    setFieldErrors({})
    setMessage('')
    try {
      const body = { name, description }
      const saved = project
        ? await api(`/projects/${project.id}`, { method: 'PUT', body })
        : await api('/projects', { method: 'POST', body })
      await api(`/projects/${saved.id}/members`, { method: 'PUT', body: { userIds: selected } })
      onSaved()
    } catch (e) {
      setFieldErrors(e.fieldErrors || {})
      if (Object.keys(e.fieldErrors || {}).length === 0) setMessage(e.message)
    }
  }

  return (
    <Dialog open onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle>{project ? 'Projekt bearbeiten' : 'Neues Projekt'}</DialogTitle>
      <DialogContent>
        {message && <Alert severity="error" sx={{ mb: 2 }}>{message}</Alert>}
        <TextField label="Name *" fullWidth margin="normal" value={name}
          onChange={(e) => setName(e.target.value)}
          error={Boolean(fieldErrors.name)} helperText={fieldErrors.name} />
        <TextField label="Beschreibung" fullWidth multiline minRows={3} margin="normal"
          value={description} onChange={(e) => setDescription(e.target.value)}
          error={Boolean(fieldErrors.description)} helperText={fieldErrors.description} />
        <Typography sx={{ mt: 2, fontWeight: 'bold' }}>Mitarbeitende zuordnen</Typography>
        <FormGroup>
          {candidates.map((u) => (
            <FormControlLabel key={u.id} label={u.fullName}
              control={<Checkbox checked={selected.includes(u.id)} onChange={() => toggle(u.id)} />} />
          ))}
        </FormGroup>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Abbrechen</Button>
        <Button variant="contained" onClick={save}>Speichern</Button>
      </DialogActions>
    </Dialog>
  )
}