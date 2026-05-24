import { useState } from 'react';
import { Card, Form, Button, Nav } from 'react-bootstrap';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function AuthPanel() {
  const [tab, setTab] = useState('login');
  const { login, register } = useAuth();
  const { showToast } = useToast();
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    setLoading(true);
    try {
      await login(form.get('login'), form.get('password'));
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    setLoading(true);
    try {
      await register(form.get('login'), form.get('password'), form.get('role'));
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card className="mx-auto shadow" style={{ maxWidth: 420 }}>
      <Card.Body>
        <Nav variant="tabs" activeKey={tab} onSelect={(k) => k && setTab(k)} className="mb-3">
          <Nav.Item>
            <Nav.Link eventKey="login">Вход</Nav.Link>
          </Nav.Item>
          <Nav.Item>
            <Nav.Link eventKey="register">Регистрация</Nav.Link>
          </Nav.Item>
        </Nav>

        {tab === 'login' ? (
          <Form onSubmit={handleLogin}>
            <Form.Group className="mb-3">
              <Form.Label>Логин</Form.Label>
              <Form.Control name="login" required autoComplete="username" />
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Пароль</Form.Label>
              <Form.Control name="password" type="password" required autoComplete="current-password" />
            </Form.Group>
            <Button type="submit" variant="primary" className="w-100" disabled={loading}>
              {loading ? '...' : 'Войти'}
            </Button>
          </Form>
        ) : (
          <Form onSubmit={handleRegister}>
            <Form.Group className="mb-3">
              <Form.Label>Логин</Form.Label>
              <Form.Control name="login" required autoComplete="username" />
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Пароль</Form.Label>
              <Form.Control name="password" type="password" required autoComplete="new-password" />
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Роль</Form.Label>
              <Form.Select name="role" defaultValue="USER">
                <option value="USER">USER</option>
                <option value="ADMIN">ADMIN</option>
              </Form.Select>
            </Form.Group>
            <Button type="submit" variant="primary" className="w-100" disabled={loading}>
              {loading ? '...' : 'Зарегистрироваться'}
            </Button>
          </Form>
        )}
      </Card.Body>
    </Card>
  );
}
