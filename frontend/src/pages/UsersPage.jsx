import { useCallback, useEffect, useState } from 'react'
import {
  Alert, Box, Button, MenuItem, Paper, Select, Table, TableBody, TableCell, TableHead,
  TableRow, Typography,
} from '@mui/material'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Layout from '../Layout'
import UserDialog from '../components/UserDialog'
import { ROLE_LABELS } from '../labels'

export default function UsersPage() {
  const { user } = useAuth()
  const [users, setUsers] = useState([])
  const [error, setError] = useState('')
  const [dialog, setDialog] = useState(false)

  const load = useCallback(async () => {
    try {
      setUsers(await api('/users'))
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => { load() }, [load])

  async function changeRole(id, role) {
    try {
      await api(`/users/${id}/role`, { method: 'PUT', body: { role } })
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <Layout>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
        <Typography variant="h5" sx={{ flexGrow: 1, fontWeight: 'bold' }}>Benutzerverwaltung</Typography>
        <Button variant="contained" onClick={() => setDialog(true)}>+ Benutzer anlegen</Button>
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Paper>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Benutzername</TableCell>
              <TableCell>Name</TableCell>
              <TableCell sx={{ width: 260 }}>Rolle</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {users.map((u) => (
              <TableRow key={u.id}>
                <TableCell>{u.username}</TableCell>
                <TableCell>{u.fullName}</TableCell>
                <TableCell>
                  <Select size="small" fullWidth value={u.role} disabled={u.id === user.id}
                    onChange={(e) => changeRole(u.id, e.target.value)}>
                    {Object.entries(ROLE_LABELS).map(([value, label]) => (
                      <MenuItem key={value} value={value}>{label}</MenuItem>
                    ))}
                  </Select>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Paper>

      {dialog && (
        <UserDialog onClose={() => setDialog(false)} onSaved={() => { setDialog(false); load() }} />
      )}
    </Layout>
  )
}