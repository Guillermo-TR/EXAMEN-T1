package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Tarea;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.TareaRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;



    @Test
    void listarTodos_retornaListaDeTareas() {

        Tarea tarea = new Tarea(
                1L,
                "Tarea A",
                "Descripción",
                "PENDIENTE",
                "ALTA",
                null,
                true
        );

        when(tareaRepository.findAll()).thenReturn(Arrays.asList(tarea));

        List<Tarea> resultado = tareaService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tareaRepository, times(1)).findAll();
    }



    @Test
    void crear_Exitoso() {

        Proyecto proyecto = new Proyecto(
                1L,
                "Proyecto A",
                "Desc",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                null,
                true
        );

        Tarea tarea = new Tarea(
                null,
                "Nueva Tarea",
                "Descripción",
                "PENDIENTE",
                "ALTA",
                proyecto,
                true
        );

        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
        when(tareaRepository.save(tarea)).thenReturn(tarea);

        Tarea resultado = tareaService.crear(tarea);

        assertNotNull(resultado);
        assertEquals("Nueva Tarea", resultado.getTitulo());
        verify(tareaRepository, times(1)).save(tarea);
    }


    @Test
    void crear_EstadoInvalido_lanzaExcepcion() {

        Proyecto proyecto = new Proyecto(
                1L,
                "Proyecto X",
                "Desc",
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                null,
                true
        );

        Tarea tarea = new Tarea(
                null,
                "Tarea Incorrecta",
                "Descripción",
                "ESTADO_INVALIDO",
                "ALTA",
                proyecto,
                true
        );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> tareaService.crear(tarea)
        );

        assertEquals(
                "Estado inválido. Debe ser: PENDIENTE, EN_PROGRESO o COMPLETADA",
                exception.getMessage()
        );
    }
}
