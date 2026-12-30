package com.infinitaderiva.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infinitaderiva.dto.LibroResponseDTO;
import com.infinitaderiva.model.Libro;
import com.infinitaderiva.repository.LibroRepository;
import com.infinitaderiva.service.LibroService;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroService libroService;

    @Test
    void cuandoObtenerPorId_siExiste_debeRetornarLibroDTO() {
        Libro libroFalso = new Libro();
        libroFalso.setId(1L);
        libroFalso.setTitulo("Test Book");

        when(libroRepository.findById(1L)).thenReturn(Optional.of(libroFalso));

        LibroResponseDTO resultado = libroService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals("Test Book", resultado.getTitulo());
        verify(libroRepository, times(1)).findById(1L);
    }

    @Test
    void cuandoObtenerPorId_siNoExiste_debeLanzarExcepcion() {
        when(libroRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> libroService.obtenerPorId(999L));

        verify(libroRepository, times(1)).findById(999L);
    }
}