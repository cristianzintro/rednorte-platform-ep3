import { getToken } from "firebase/messaging";
import { obtenerMessaging } from "../firebase";

const VAPID_KEY = import.meta.env.VITE_FIREBASE_VAPID_KEY;

export async function solicitarPermisoNotificaciones() {
  if (!("Notification" in window)) {
    return {
      ok: false,
      message: "Este navegador no soporta notificaciones",
    };
  }

  if (!VAPID_KEY) {
    return {
      ok: false,
      message: "Falta configurar VITE_FIREBASE_VAPID_KEY",
    };
  }

  const permiso = await Notification.requestPermission();

  if (permiso !== "granted") {
    return {
      ok: false,
      message: "Permiso de notificaciones rechazado",
    };
  }

  const messaging = await obtenerMessaging();

  if (!messaging) {
    return {
      ok: false,
      message: "Firebase Messaging no esta disponible en este navegador",
    };
  }

  const serviceWorkerRegistration = await navigator.serviceWorker.register(
    "/firebase-messaging-sw.js"
  );

  const token = await getToken(messaging, {
    vapidKey: VAPID_KEY,
    serviceWorkerRegistration,
  });

  if (!token) {
    return {
      ok: false,
      message: "No se pudo generar el token FCM",
    };
  }

  console.log("Token FCM generado:", token);
  prepararEnvioTokenAlBackend(token);

  return {
    ok: true,
    token,
    message: "Notificaciones activadas correctamente",
  };
}

export function prepararEnvioTokenAlBackend(token) {
  console.log("Token FCM listo para enviar al backend mas adelante:", token);
}
