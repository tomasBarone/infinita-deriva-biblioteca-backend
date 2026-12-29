package com.infinitaderiva.mapper;

import org.springframework.stereotype.Component;

import com.infinitaderiva.dto.LibroAnalisisResponseDTO;
import com.infinitaderiva.model.LibroAnalisis;

@Component
public class AnalisisMapper {

	
	public LibroAnalisisResponseDTO toResponseDTO(LibroAnalisis libroAnalisis) {
		
		LibroAnalisisResponseDTO dto = new LibroAnalisisResponseDTO();
		dto.setEjePsicologico(libroAnalisis.getEjePsicologico());
		dto.setIntroduccionTeorica(libroAnalisis.getIntroduccionTeorica());
		dto.setMapaSensaciones(libroAnalisis.getMapaSensaciones());
		dto.setSustratoFilosofico(libroAnalisis.getSustratoFilosofico());
		dto.setLibro(libroAnalisis.getLibro().getTitulo());
		dto.setId(libroAnalisis.getId());
		
		return dto;
		
	}
	
	
	
}
