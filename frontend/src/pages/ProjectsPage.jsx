import { useCallback, useEffect, useState } from 'react'
import {
  Alert, Box, Button, FormControlLabel, IconButton, LinearProgress, Paper, Switch,
  Table, TableBody, TableCell, TableHead, TableRow, Tooltip, Typography,
} from '@mui/material'
import EditIcon from '@mui/icons-material/Edit'
import ArchiveIcon from '@mui/icons-material/Archive'
import UnarchiveIcon from '@mui/icons-material/Unarchive'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Layout from '../Layout'
import ProjectDialog from '../components/ProjectDialog'

export default function ProjectsPage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [projects, setProjects] = useState([])
  const [showArchived, setShowArchived] = useState(false)
  const [error, setError] = useState('')
  const [dialog, setDialog] = useState(null) // null = zu, 'new' oder ein Projekt

  const load = useCallback(async () => {
    try {
      setProjects(await api(`/projects?includeArchived=${showArchived}`))
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [showArchived])

  useEffect(() => { load() }, [load])

  async function toggleArchive(e, p) {
    e.stopPropagation()
    try {
      await api(`/projects/${p.id}/${p.archived ? 'unarchive' : 'archive'}`, { method: 'PUT' })
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const isManager = user.role === 'PROJECT_MANAGER'

  return (
    <Layout>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
        <Typography variant="h5" sx={{ flexGrow: 1, fontWeight: 'bold' }}>Meine Projekte</Typography>
        {isManager && (
          <Button variant="contained" onClick={() => setDialog('new')}>+ Neues Projekt</Button>
        )}
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Paper>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Name</TableCell>
              <TableCell>Leitung</TableCell>
              <TableCell>Mitglieder</TableCell>
              <TableCell sx={{ width: 240 }}>Fortschritt</TableCell>
              <TableCell align="right">Aktionen</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {projects.map((p) => (
              <TableRow key={p.id} hover sx={{ cursor: 'pointer', opacity: p.archived ? 0.6 : 1 }}
                onClick={() => navigate(`/projects/${p.id}`)}>
                <TableCell>{p.name}{p.archived ? ' (archiviert)' : ''}</TableCell>
                <TableCell>{p.projectManagerName}</TableCell>
                <TableCell>{p.memberIds.length}</TableCell>
                <TableCell>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <LinearProgress variant="determinate" value={p.progressPercent} sx={{ flexGrow: 1, height: 8, borderRadius: 4 }} />
                    <Typography variant="body2">{p.progressPercent} %</Typography>
                  </Box>
                </TableCell>
                <TableCell align="right">
                  {isManager && p.projectManagerId === user.id && (
                    <>
                      <Tooltip title="Bearbeiten">
                        <IconButton onClick={(e) => { e.stopPropagation(); setDialog(p) }}>
                          <EditIcon />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title={p.archived ? 'Wiederherstellen' : 'Archivieren'}>
                        <IconButton onClick={(e) => toggleArchive(e, p)}>
                          {p.archived ? <UnarchiveIcon /> : <ArchiveIcon />}
                        </IconButton>
                      </Tooltip>
                    </>
                  )}
                </TableCell>
              </TableRow>
            ))}
            {projects.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} align="center">Keine Projekte vorhanden.</TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </Paper>

      <FormControlLabel sx={{ mt: 1 }}
        control={<Switch checked={showArchived} onChange={(e) => setShowArchived(e.target.checked)} />}
        label="Archivierte Projekte anzeigen" />

      {dialog && (
        <ProjectDialog
          project={dialog === 'new' ? null : dialog}
          onClose={() => setDialog(null)}
          onSaved={() => { setDialog(null); load() }}
        />
      )}
    </Layout>
  )
}