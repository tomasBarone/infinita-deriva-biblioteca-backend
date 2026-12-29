package com.infinitaderiva.event.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.infinitaderiva.event.LibroReservadoEvent;
import com.infinitaderiva.service.LibroService;

@Component
public class StockListener {

    private final LibroService libroService;

    public StockListener(LibroService libroService) {
        this.libroService = libroService;
    }

    @EventListener
    public void procesarReservaEjemplares(LibroReservadoEvent event) {
        libroService.actualizarStock(event.getLibroId(), event.getCantidad());
    }
}