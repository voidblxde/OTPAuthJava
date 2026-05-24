import { useCallback, useEffect, useState } from 'react';
import { Card, Form, Button, Table, Row, Col } from 'react-bootstrap';
import { adminApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function AdminPanel() {
  const { token } = useAuth();
  const { showToast } = useToast();
  const [users, setUsers] = useState([]);
  const [loadingUsers, setLoadingUsers] = useState(false);
  const [savingConfig, setSavingConfig] = useState(false);

  const loadUsers = useCallback(async () => {
    setLoadingUsers(true);
    try {
      const data = await adminApi.listUsers(token);
      setUsers(data);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoadingUsers(false);
    }
  }, [token, showToast]);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  const handleConfig = async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    setSavingConfig(true);
    try {
      await adminApi.updateConfig(token, {
        code_length: parseInt(form.get('code_length'), 10),
        ttl_seconds: parseInt(form.get('ttl_seconds'), 10),
      });
      showToast('Настройки сохранены');
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setSavingConfig(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Удалить пользователя?')) return;
    try {
      await adminApi.deleteUser(token, id);
      showToast('Пользователь удалён');
      loadUsers();
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  return (
    <Card className="shadow-sm border-primary">
      <Card.Body>
        <Card.Title className="mb-4">Админ-панель</Card.Title>
        <Row className="g-4">
          <Col md={6}>
            <h6 className="text-secondary mb-3">Настройки OTP</h6>
            <Form onSubmit={handleConfig} className="d-flex flex-wrap gap-3 align-items-end">
              <Form.Group>
                <Form.Label>Длина кода</Form.Label>
                <Form.Control name="code_length" type="number" min="4" max="10" defaultValue="6" required style={{ width: 100 }} />
              </Form.Group>
              <Form.Group>
                <Form.Label>TTL (сек)</Form.Label>
                <Form.Control name="ttl_seconds" type="number" min="1" defaultValue="300" required style={{ width: 100 }} />
              </Form.Group>
              <Button type="submit" variant="secondary" disabled={savingConfig}>
                {savingConfig ? '...' : 'Сохранить'}
              </Button>
            </Form>
          </Col>
          <Col md={6}>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h6 className="text-secondary mb-0">Пользователи</h6>
              <Button variant="outline-secondary" size="sm" onClick={loadUsers} disabled={loadingUsers}>
                Обновить
              </Button>
            </div>
            <Table striped bordered hover responsive size="sm" variant="dark">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Логин</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {users.length === 0 ? (
                  <tr>
                    <td colSpan={3} className="text-center text-secondary">
                      {loadingUsers ? 'Загрузка...' : 'Нет пользователей'}
                    </td>
                  </tr>
                ) : (
                  users.map((u) => (
                    <tr key={u.id}>
                      <td>{u.id}</td>
                      <td>{u.login}</td>
                      <td>
                        <Button variant="danger" size="sm" onClick={() => handleDelete(u.id)}>
                          Удалить
                        </Button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </Table>
          </Col>
        </Row>
      </Card.Body>
    </Card>
  );
}
