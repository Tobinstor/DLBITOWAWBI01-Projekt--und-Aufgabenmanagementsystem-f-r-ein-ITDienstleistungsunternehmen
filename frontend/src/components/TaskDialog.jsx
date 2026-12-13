import { useState } from 'react'
import {
  Alert, Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, TextField,
} from '@mui/material'
import { api } from '../api'
import { STATUS_LABELS } from '../labels'

export default function TaskDialog({ task, projectId, people, onClose, onSaved }) {
  const [title, setTitle] = useState(task?.title ?? '')
  const [description, setDescription] = useState(task?.description ?? '')
  const [assigneeId, setAssigneeId] = useState(task?.assigneeId ?? '')
  const [status, setStatus] = useState(task?.status ?? 'OPEN')
  const [fieldErrors, setFieldErrors] = useState({})
  const [message, setMessage] = useState('')

  async function save() {
    setFieldErrors({})
    setMessage('')
    const body = { title, description, assigneeId: assigneeId === '' ? null : assigneeId, status }
    try {
      if (task) {
        await api(`/tasks/${task.id}`, { method: 'PUT', body })
      } else {
        await api(`/projects/${projectId}/tasks`, { method: 'POST', body })
      }
      onSaved()
    } catch (e) {
      setFieldErrors(e.fieldErrors || {})
      if (Object.keys(e.fieldErrors || {}).length === 0) setMessage(e.message)
    }
  }

  return (
    <Dialog open onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle>{task ? 'Aufgabe bearbeiten' : 'Neue Aufgabe'}</DialogTitle>
      <DialogContent>
        {message && <Alert severity="error" sx={{ mb: 2 }}>{message}</Alert>}
        <TextField label="Titel *" fullWidth margin="normal" value={title}
          onChange={(e) => setTitle(e.target.value)}
          error={Boolean(fieldErrors.title)} helperText={fieldErrors.title} />
        <TextField label="Beschreibung" fullWidth multiline minRows={3} margin="normal"
          value={description} onChange={(e) => setDescription(e.target.value)}
          error={Boolean(fieldErrors.description)} helperText={fieldErrors.description} />
        <TextField select label="Bearbeiter" fullWidth margin="normal" value={assigneeId}
          onChange={(e) => setAssigneeId(e.target.value)}>
          <MenuItem value="">– niemand –</MenuItem>
          {people.map((p) => <MenuItem key={p.id} value={p.id}>{p.name}</MenuItem>)}
        </TextField>
        <TextField select label="Status" fullWidth margin="normal" value={status}
          onChange={(e) => setStatus(e.target.value)}>
          {Object.entries(STATUS_LABELS).map(([value, label]) => (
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