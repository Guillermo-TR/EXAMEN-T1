package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ProyectoService proyectoService;


    @Test
    void listarTodos_retornaListaDeProyectos() {
        Proyecto proyecto = new Proyecto(
                1L,
                "Proyecto A",
                "Descripción",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                null,
                true
        );

        when(proyectoRepository.findAll()).thenReturn(Arrays.asList(proyecto));

        List<Proyecto> resultado = proyectoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(proyectoRepository, times(1)).findAll();
    }


    @Test
    void buscarPorId_Exitoso() {
        Proyecto proyecto = new Proyecto(
                1L,
                "Proyecto A",
                "Descripción",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                null,
                true
        );

        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));

        Optional<Proyecto> resultado = proyectoService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Proyecto A", resultado.get().getNombre());
    }


    @Test
    void crear_Exitoso() {
        Usuario usuario = new Usuario(1L, "Juan Perez", "juan@example.com", "ADMIN", true);

        Proyecto proyecto = new Proyecto(
                null,
                "Proyecto Nuevo",
                "Descripción",
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                usuario,
                true
        );

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(proyectoRepository.save(proyecto)).thenReturn(proyecto);

        Proyecto resultado = proyectoService.crear(proyecto);

        assertNotNull(resultado);
        assertEquals("Proyecto Nuevo", resultado.getNombre());
        verify(proyectoRepository, times(1)).save(proyecto);
    }


    @Test
    void crear_FechaInvalida_lanzaExcepcion() {

        Usuario usuario = new Usuario(1L, "Juan Perez", "juan@example.com", "ADMIN", true);

        Proyecto proyecto = new Proyecto(
                null,
                "Proyecto Incorrecto",
                "desc",
                LocalDate.of(2025, 5, 10),
                LocalDate.of(2025, 5, 1),
                usuario,
                true
        );



        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> proyectoService.crear(proyecto),
                "Debe lanzar excepción por fecha inválida"
        );

        assertEquals("La fecha de fin debe ser mayor a la fecha de inicio", exception.getMessage());
    }
}
