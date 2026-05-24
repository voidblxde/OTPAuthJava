import Header from './components/Header';
import AuthPanel from './components/AuthPanel';
import OtpGenerate from './components/OtpGenerate';
import OtpValidate from './components/OtpValidate';
import AdminPanel from './components/AdminPanel';
import { useAuth } from './context/AuthContext';
import { Container, Row, Col } from 'react-bootstrap';

export default function App() {
  const { user, isAdmin } = useAuth();

  return (
    <>
      <Header />
      <Container className="pb-5">
        {!user ? (
          <AuthPanel />
        ) : (
          <>
            <Row className="g-3 mb-3">
              <Col md={6}>
                <OtpGenerate />
              </Col>
              <Col md={6}>
                <OtpValidate />
              </Col>
            </Row>
            {isAdmin && <AdminPanel />}
          </>
        )}
      </Container>
    </>
  );
}
