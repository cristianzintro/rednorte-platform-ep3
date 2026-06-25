self.addEventListener("push", (event) => {
  const data = event.data ? event.data.json() : {};
  const notification = data.notification || {};

  event.waitUntil(
    self.registration.showNotification(notification.title || "RedNorte", {
      body: notification.body || "Tienes una nueva notificacion",
      icon: "/favicon.svg",
    })
  );
});
