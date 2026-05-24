import { useState } from 'react';
import { Card, Form, Button } from 'react-bootstrap';
import { otpApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function OtpGenerate() {
  const { token } = useAuth();
  const { showToast } = useToast();
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    const body = {
      channel: form.get('channel'),
      recipient: form.get('recipient'),
    };
    const opId = form.get('operation_id');
    if (opId) body.operation_id = opId;

    setLoading(true);
    try {
      await otpApi.generate(token, body);
      showToast('Код отправлен');
      e.target.reset();
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card className="h-100 shadow-sm">
      <Card.Body>
        <Card.Title>Генерация OTP</Card.Title>
        <Form onSubmit={handleSubmit}>
          <Form.Group className="mb-3">
            <Form.Label>Канал</Form.Label>
            <Form.Select name="channel" defaultValue="FILE">
              <option value="FILE">FILE</option>
              <option value="SMS">SMS</option>
              <option value="EMAIL">EMAIL</option>
              <option value="TELEGRAM">TELEGRAM</option>
            </Form.Select>
          </Form.Group>
          <Form.Group className="mb-3">
            <Form.Label>Получатель</Form.Label>
            <Form.Control name="recipient" required />
          </Form.Group>
          <Form.Group className="mb-3">
            <Form.Label>Operation ID</Form.Label>
            <Form.Control name="operation_id" />
          </Form.Group>
          <Button type="submit" variant="primary" disabled={loading}>
            {loading ? '...' : 'Отправить'}
          </Button>
        </Form>
      </Card.Body>
    </Card>
  );
}
