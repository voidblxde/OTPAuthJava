import { useState } from 'react';
import { Card, Form, Button, Alert } from 'react-bootstrap';
import { otpApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function OtpValidate() {
  const { token } = useAuth();
  const { showToast } = useToast();
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    const body = { code: form.get('code') };
    const opId = form.get('operation_id');
    if (opId) body.operation_id = opId;

    setLoading(true);
    setResult(null);
    try {
      const data = await otpApi.validate(token, body);
      setResult(data.valid);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card className="h-100 shadow-sm">
      <Card.Body>
        <Card.Title>Проверка OTP</Card.Title>
        <Form onSubmit={handleSubmit}>
          <Form.Group className="mb-3">
            <Form.Label>Код</Form.Label>
            <Form.Control name="code" required pattern="\d{4,10}" inputMode="numeric" />
          </Form.Group>
          <Form.Group className="mb-3">
            <Form.Label>Operation ID</Form.Label>
            <Form.Control name="operation_id" />
          </Form.Group>
          <Button type="submit" variant="primary" disabled={loading}>
            {loading ? '...' : 'Проверить'}
          </Button>
        </Form>
        {result !== null && (
          <Alert variant={result ? 'success' : 'danger'} className="mt-3 mb-0">
            {result ? 'Код верный' : 'Код неверный'}
          </Alert>
        )}
      </Card.Body>
    </Card>
  );
}
