import { useState } from "react";
import { solicitarPermisoNotificaciones } from "../services/firebaseMessagingService";

function PatientDashboard({ usuario, onNavigate, onLogout }) {
  const [mensajeNotificaciones, setMensajeNotificaciones] = useState("");
  const [activandoNotificaciones, setActivandoNotificaciones] = useState(false);

  const activarNotificaciones = async () => {
    setActivandoNotificaciones(true);
    setMensajeNotificaciones("");

    try {
      const resultado = await solicitarPermisoNotificaciones();
      setMensajeNotificaciones(resultado.message);
    } catch (error) {
      console.error("Error al activar notificaciones", error);
      setMensajeNotificaciones("No se pudieron activar las notificaciones");
    } finally {
      setActivandoNotificaciones(false);
    }
  };

  return (
    <div className="page">
      <div className="dashboard-shell">
        <header className="dashboard-header">
          <div>
            <p className="eyebrow">Portal Paciente</p>
            <h1>Hola, {usuario?.nombre || "paciente"}</h1>
            <p className="subtitle">
              Consulta especialidades, doctores y estado de tus solicitudes médicas.
            </p>
          </div>

          <button className="btn secondary" onClick={onLogout}>
            Cerrar sesión
          </button>
        </header>

        <section className="dashboard-grid">
          <button className="option-card" onClick={() => onNavigate("doctors")}>
            <h3>Doctores</h3>
            <p>Revisa profesionales disponibles por especialidad.</p>
          </button>

          <button className="option-card" onClick={() => onNavigate("specialties")}>
            <h3>Especialidades</h3>
            <p>Consulta áreas médicas y solicita atención.</p>
          </button>

          <button className="option-card" onClick={() => onNavigate("create-request")}>
            <h3>Solicitar hora</h3>
            <p>Ingresa una solicitud para atención médica.</p>
          </button>

          <button className="option-card" onClick={() => onNavigate("my-requests")}>
            <h3>Mis solicitudes</h3>
            <p>Revisa estado, prioridad y lista de espera.</p>
          </button>

          <button
            className="option-card"
            onClick={activarNotificaciones}
            disabled={activandoNotificaciones}
          >
            <h3>Activar notificaciones</h3>
            <p>
              Recibe avisos cuando cambie el estado de tus solicitudes médicas.
            </p>
            {mensajeNotificaciones && (
              <span className="subtitle">{mensajeNotificaciones}</span>
            )}
          </button>
        </section>
      </div>
    </div>
  );
}

export default PatientDashboard;
