package cl.rednorte.authservice.service;

import cl.rednorte.authservice.dto.AuthResponse;
import cl.rednorte.authservice.dto.LoginRequest;
import cl.rednorte.authservice.dto.RegistroRequest;
import cl.rednorte.authservice.dto.UsuarioResponse;
import cl.rednorte.authservice.model.EstadoUsuario;
import cl.rednorte.authservice.model.Rol;
import cl.rednorte.authservice.model.Usuario;
import cl.rednorte.authservice.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RecaptchaService recaptchaService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void registrarUsuario_deberiaGuardarUsuarioCuandoDatosSonValidos() {
        RegistroRequest request = new RegistroRequest();
        request.setRut("80111224-5");
        request.setNombre("Paciente");
        request.setApellido("Prueba");
        request.setEmail("paciente.prueba@rednorte.cl");
        request.setPassword("123456");
        request.setTelefono("912345678");
        request.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        request.setRol(Rol.PACIENTE);
        request.setRecaptchaToken("TOKEN_VALIDO");

        when(recaptchaService.validarToken("TOKEN_VALIDO")).thenReturn(true);
        when(usuarioRepository.existsByRut("80111224-5")).thenReturn(false);
        when(usuarioRepository.existsByEmail("paciente.prueba@rednorte.cl"))
                .thenReturn(false);
        when(passwordEncoder.encode("123456"))
                .thenReturn("PASSWORD_ENCRIPTADA");

        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(1L);
            return usuario;
        });

        AuthResponse response = usuarioService.registrarUsuario(request);

        assertNotNull(response);
        assertEquals("Usuario registrado correctamente", response.getMensaje());
        assertEquals("paciente.prueba@rednorte.cl", response.getEmail());
        assertEquals(Rol.PACIENTE, response.getRol());
        assertEquals(EstadoUsuario.ACTIVO, response.getEstado());

        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void login_deberiaRetornarUsuarioCuandoCredencialesSonCorrectas() {
        LoginRequest request = new LoginRequest();
        request.setIdentificador("paciente.prueba@rednorte.cl");
        request.setPassword("123456");
        request.setRecaptchaToken("TOKEN_VALIDO");

        Usuario usuario = Usuario.builder()
                .id(1L)
                .rut("80111224-5")
                .nombre("Paciente")
                .apellido("Prueba")
                .email("paciente.prueba@rednorte.cl")
                .password("PASSWORD_ENCRIPTADA")
                .rol(Rol.PACIENTE)
                .estado(EstadoUsuario.ACTIVO)
                .build();

        when(recaptchaService.validarToken("TOKEN_VALIDO")).thenReturn(true);
        when(usuarioRepository.findByEmailOrRut(
                "paciente.prueba@rednorte.cl",
                "PACIENTEPRUEBA@REDNORTECL"
        )).thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                "123456",
                "PASSWORD_ENCRIPTADA"
        )).thenReturn(true);

        AuthResponse response = usuarioService.login(request);

        assertNotNull(response);
        assertEquals("Inicio de sesion exitoso", response.getMensaje());
        assertEquals("paciente.prueba@rednorte.cl", response.getEmail());
        assertEquals(Rol.PACIENTE, response.getRol());
    }

    @Test
    void login_deberiaLanzarErrorCuandoPasswordEsIncorrecta() {
        LoginRequest request = new LoginRequest();
        request.setIdentificador("paciente.prueba@rednorte.cl");
        request.setPassword("incorrecta");
        request.setRecaptchaToken("TOKEN_VALIDO");

        Usuario usuario = Usuario.builder()
                .id(1L)
                .rut("80111224-5")
                .nombre("Paciente")
                .apellido("Prueba")
                .email("paciente.prueba@rednorte.cl")
                .password("PASSWORD_ENCRIPTADA")
                .rol(Rol.PACIENTE)
                .estado(EstadoUsuario.ACTIVO)
                .build();

        when(recaptchaService.validarToken("TOKEN_VALIDO")).thenReturn(true);
        when(usuarioRepository.findByEmailOrRut(
                "paciente.prueba@rednorte.cl",
                "PACIENTEPRUEBA@REDNORTECL"
        )).thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                "incorrecta",
                "PASSWORD_ENCRIPTADA"
        )).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> usuarioService.login(request)
        );

        assertEquals("Password incorrecta", exception.getMessage());
    }

    @Test
    void login_deberiaLanzarErrorCuandoRecaptchaEsInvalido() {
        LoginRequest request = new LoginRequest();
        request.setIdentificador("paciente.prueba@rednorte.cl");
        request.setPassword("123456");
        request.setRecaptchaToken("TOKEN_INVALIDO");

        when(recaptchaService.validarToken("TOKEN_INVALIDO"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> usuarioService.login(request)
        );

        assertEquals(
                "reCAPTCHA invalido o expirado",
                exception.getMessage()
        );

        verifyNoInteractions(usuarioRepository, passwordEncoder);
    }

    @Test
    void buscarPorId_deberiaRetornarUsuarioCuandoExiste() {
        Usuario usuario = Usuario.builder()
                .id(1L)
                .rut("80111224-5")
                .nombre("Paciente")
                .apellido("Prueba")
                .email("paciente.prueba@rednorte.cl")
                .telefono("912345678")
                .fechaNacimiento(LocalDate.of(2000, 1, 1))
                .rol(Rol.PACIENTE)
                .estado(EstadoUsuario.ACTIVO)
                .build();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        UsuarioResponse response = usuarioService.buscarPorId(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("80111224-5", response.getRut());
        assertEquals("Paciente", response.getNombre());
        assertEquals("Prueba", response.getApellido());
        assertEquals(
                "paciente.prueba@rednorte.cl",
                response.getEmail()
        );
        assertEquals(Rol.PACIENTE, response.getRol());
        assertEquals(EstadoUsuario.ACTIVO, response.getEstado());

        verify(usuarioRepository, times(1)).findById(1L);
    }
}