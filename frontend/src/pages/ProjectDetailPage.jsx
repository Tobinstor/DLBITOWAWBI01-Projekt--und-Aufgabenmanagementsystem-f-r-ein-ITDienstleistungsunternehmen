import { useCallback, useEffect, useState } from 'react'
import {
  Alert, Box, Button, Chip, IconButton, LinearProgress, MenuItem, Paper, Select,
  Table, TableBody, TableCell, TableHead, TableRow, Typography,
} from '@mui/material'
import EditIcon from '@mui/icons-material/Edit'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import { useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Layout from '../Layout'
import ProjectDialog from '../components/ProjectDialog'
import TaskDialog from '../components/TaskDialog'
import { STATUS_LABELS } from '../labels'

export default function ProjectDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [project, setProject] = useState(null)
  const [tasks, setTasks] = useState([])
  const [error, setError] = useState('')
  const [projectDialog, setProjectDialog] = useState(false)
  const [taskDialog, setTaskDialog] = useState(null) // null = zu, 'new' oder eine Aufgabe

  const load = useCallback(async () => {
    try {
      const [p, t] = await Promise.all([api(`/projects/${id}`), api(`/projects/${id}/tasks`)])
      setProject(p)
      setTasks(t)
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [id])

  useEffect(() => { load() }, [load])

  async function changeStatus(taskId, status) {
    try {
      await api(`/tasks/${taskId}/status`, { method: 'PUT', body: { status } })
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  if (!project) {
    return (
      <Layout>
        {error ? <Alert severity="error">{error}</Alert> : <Typography>Lädt…</Typography>}
        <Button sx={{ mt: 2 }} onClick={() => navigate('/')}>Zurück zur Übersicht</Button>
      </Layout>
    )
  }

  const canEdit = user.role === 'PROJECT_MANAGER' && project.projectManagerId === user.id
  const people = [
    { id: project.projectManagerId, name: project.projectManagerName },
    ...project.memberIds.map((mid, i) => ({ id: mid, name: project.memberNames[i] })),
  ]

  return (
    <Layout>
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2 }}>
        <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/')}>Zurück</Button>
        <Typography variant="h5" sx={{ flexGrow: 1, fontWeight: 'bold' }}>
          {project.name} {project.archived && <Chip label="Archiviert" size="small" />}
        </Typography>
        {canEdit && (
          <Button variant="outlined" onClick={() => setProjectDialog(true)}>Bearbeiten</Button>
        )}
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Paper sx={{ p: 2, mb: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 1 }}>
          <Typography sx={{ fontWeight: 'bold' }}>Fortschritt</Typography>
          <LinearProgress variant="determinate" value={project.progressPercent}
            sx={{ flexGrow: 1, height: 10, borderRadius: 5 }} />
          <Typography variant="body2">
            {project.progressPercent} % ({project.doneCount} von {project.taskCount} erledigt)
          </Typography>
        </Box>
        <Typography>
          <b>Leitung:</b> {project.projectManagerName}
        </Typography>
        <Typography>
          <b>Mitarbeitende:</b> {project.memberNames.length ? project.memberNames.join(', ') : '–'}
        </Typography>
        {project.description && <Typography sx={{ mt: 1 }} color="text.secondary">{project.description}</Typography>}
      </Paper>

      <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
        <Typography variant="h6" sx={{ flexGrow: 1 }}>Aufgaben</Typography>
        <Button variant="contained" onClick={() => setTaskDialog('new')}>+ Neue Aufgabe</Button>
      </Box>

      <Paper>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Titel</TableCell>
              <TableCell>Bearbeiter</TableCell>
              <TableCell sx={{ width: 220 }}>Status</TableCell>
              <TableCell align="right">Aktion</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {tasks.map((t) => (
              <TableRow key={t.id}>
                <TableCell>{t.title}</TableCell>
                <TableCell>{t.assigneeName || '–'}</TableCell>
                <TableCell>
                  <Select size="small" fullWidth value={t.status}
                    onChange={(e) => changeStatus(t.id, e.target.value)}>
                    {Object.entries(STATUS_LABELS).map(([value, label]) => (
                      <MenuItem key={value} value={value}>{label}</MenuItem>
                    ))}
                  </Select>
                </TableCell>
                <TableCell align="right">
                  <IconButton onClick={() => setTaskDialog(t)}><EditIcon /></IconButton>
                </TableCell>
              </TableRow>
            ))}
            {tasks.length === 0 && (
              <TableRow>
                <TableCell colSpan={4} align="center">Noch keine Aufgaben.</TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </Paper>

      {projectDialog && (
        <ProjectDialog project={project} onClose={() => setProjectDialog(false)}
          onSaved={() => { setProjectDialog(false); load() }} />
      )}
      {taskDialog && (
        <TaskDialog task={taskDialog === 'new' ? null : taskDialog} projectId={project.id}
          people={people} onClose={() => setTaskDialog(null)}
          onSaved={() => { setTaskDialog(null); load() }} />
      )}
    </Layout>
  )
}