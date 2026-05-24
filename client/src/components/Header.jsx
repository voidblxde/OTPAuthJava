import { Navbar, Container, Badge, Button } from 'react-bootstrap';
import { useAuth } from '../context/AuthContext';

export default function Header() {
  const { user, logout } = useAuth();

  return (
    <Navbar bg="dark" variant="dark" className="mb-4 border-bottom border-secondary">
      <Container>
        <Navbar.Brand>OTP Auth</Navbar.Brand>
        {user && (
          <div className="d-flex align-items-center gap-3 ms-auto">
            <span className="text-secondary">{user.login}</span>
            <Badge bg={user.role === 'ADMIN' ? 'primary' : 'secondary'}>{user.role}</Badge>
            <Button variant="outline-light" size="sm" onClick={logout}>
              Выйти
            </Button>
          </div>
        )}
      </Container>
    </Navbar>
  );
}
