import { AppBar, Box, Button, Container, Toolbar, Typography } from '@mui/material'
import LogoutIcon from '@mui/icons-material/Logout'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import { ROLE_LABELS } from './labels'

export default function Layout({ children }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <>
      <AppBar position="static" sx={{ bgcolor: '#37474f' }}>
        <Toolbar>
          <Typography variant="h6" sx={{ mr: 4 }}>▣ ProjektManager</Typography>
          <Button color="inherit" onClick={() => navigate('/')}>Projekte</Button>
          {user.role === 'ADMIN' && (
            <Button color="inherit" onClick={() => navigate('/users')}>Benutzer</Button>
          )}
          <Box sx={{ flexGrow: 1 }} />
          <Typography variant="body2" sx={{ mr: 2 }}>
            {user.fullName} ({ROLE_LABELS[user.role]})
          </Typography>
          <Button color="inherit" startIcon={<LogoutIcon />} onClick={handleLogout}>
            Logout
          </Button>
        </Toolbar>
      </AppBar>
      <Container maxWidth="lg" sx={{ py: 3 }}>{children}</Container>
    </>
  )
}