package cl.rednorte.rednorte_bff_service.controller;

import cl.rednorte.rednorte_bff_service.config.ServiciosRedNorteProperties;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class BffControllerTest {

    @Test
    void health_deberiaResponderMensajeActivo() {
        BffHealthController controller = new BffHealthController();

        ResponseEntity<String> response = controller.health();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(
                "BFF RedNorte activo en puerto 8080",
                response.getBody()
        );
    }

    @Test
    void redirigirAuth_deberiaEnviarPeticionAAuthService() {
        ServiciosRedNorteProperties servicios = crearServiciosProperties();
        RestTemplate restTemplateMock = mock(RestTemplate.class);

        BffProxyController controller = new BffProxyController(servicios);
        ReflectionTestUtils.setField(
                controller,
                "restTemplate",
                restTemplateMock
        );

        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/api/auth/login");

        byte[] cuerpo = """
                {
                  "identificador":"admin.rednorte@rednorte.cl",
                  "password":"123456"
                }
                """.getBytes(StandardCharsets.UTF_8);

        when(restTemplateMock.exchange(
                eq(URI.create("http://localhost:8085/api/auth/login")),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(byte[].class)
        )).thenReturn(
                ResponseEntity.ok(
                        "login ok".getBytes(StandardCharsets.UTF_8)
                )
        );

        ResponseEntity<byte[]> response =
                controller.redirigirAuth(request, cuerpo);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(
                "login ok",
                new String(response.getBody(), StandardCharsets.UTF_8)
        );

        verify(restTemplateMock, times(1)).exchange(
                eq(URI.create("http://localhost:8085/api/auth/login")),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(byte[].class)
        );
    }

    @Test
    void redirigirListaEspera_deberiaEnviarPeticionAListaEsperaService() {
        ServiciosRedNorteProperties servicios = crearServiciosProperties();
        RestTemplate restTemplateMock = mock(RestTemplate.class);

        BffProxyController controller = new BffProxyController(servicios);
        ReflectionTestUtils.setField(
                controller,
                "restTemplate",
                restTemplateMock
        );

        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/api/solicitudes");

        when(restTemplateMock.exchange(
                eq(URI.create(
                        "http://localhost:8082/api/solicitudes"
                )),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        )).thenReturn(
                ResponseEntity.ok(
                        "[]".getBytes(StandardCharsets.UTF_8)
                )
        );

        ResponseEntity<byte[]> response =
                controller.redirigirListaEspera(request, null);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(
                "[]",
                new String(response.getBody(), StandardCharsets.UTF_8)
        );

        verify(restTemplateMock, times(1)).exchange(
                eq(URI.create(
                        "http://localhost:8082/api/solicitudes"
                )),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        );
    }

    @Test
    void redirigirReasignacion_deberiaEnviarPeticionAReasignacionService() {
        ServiciosRedNorteProperties servicios = crearServiciosProperties();
        RestTemplate restTemplateMock = mock(RestTemplate.class);

        BffProxyController controller = new BffProxyController(servicios);
        ReflectionTestUtils.setField(
                controller,
                "restTemplate",
                restTemplateMock
        );

        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "GET",
                        "/api/reasignaciones"
                );

        when(restTemplateMock.exchange(
                eq(URI.create(
                        "http://localhost:8083/api/reasignaciones"
                )),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        )).thenReturn(
                ResponseEntity.ok(
                        "[]".getBytes(StandardCharsets.UTF_8)
                )
        );

        ResponseEntity<byte[]> response =
                controller.redirigirReasignacion(request, null);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(
                "[]",
                new String(response.getBody(), StandardCharsets.UTF_8)
        );

        verify(restTemplateMock, times(1)).exchange(
                eq(URI.create(
                        "http://localhost:8083/api/reasignaciones"
                )),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        );
    }

    @Test
    void redirigirListaEspera_deberiaConservarQueryString() {
        ServiciosRedNorteProperties servicios = crearServiciosProperties();
        RestTemplate restTemplateMock = mock(RestTemplate.class);

        BffProxyController controller = new BffProxyController(servicios);
        ReflectionTestUtils.setField(
                controller,
                "restTemplate",
                restTemplateMock
        );

        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/api/solicitudes");

        request.setQueryString("estado=PENDIENTE");

        when(restTemplateMock.exchange(
                eq(URI.create(
                        "http://localhost:8082/api/solicitudes?estado=PENDIENTE"
                )),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        )).thenReturn(
                ResponseEntity.ok(
                        "[]".getBytes(StandardCharsets.UTF_8)
                )
        );

        ResponseEntity<byte[]> response =
                controller.redirigirListaEspera(request, null);

        assertEquals(200, response.getStatusCode().value());

        verify(restTemplateMock, times(1)).exchange(
                eq(URI.create(
                        "http://localhost:8082/api/solicitudes?estado=PENDIENTE"
                )),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        );
    }

    private ServiciosRedNorteProperties crearServiciosProperties() {
        ServiciosRedNorteProperties servicios =
                new ServiciosRedNorteProperties();

        ReflectionTestUtils.setField(
                servicios,
                "authUrl",
                "http://localhost:8085"
        );

        ReflectionTestUtils.setField(
                servicios,
                "listaEsperaUrl",
                "http://localhost:8082"
        );

        ReflectionTestUtils.setField(
                servicios,
                "reasignacionUrl",
                "http://localhost:8083"
        );

        return servicios;
    }
}