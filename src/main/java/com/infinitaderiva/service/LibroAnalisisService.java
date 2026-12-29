package com.infinitaderiva.service;

import org.springframework.stereotype.Service;

import com.infinitaderiva.dto.LibroAnalisisRequestDTO;
import com.infinitaderiva.dto.LibroAnalisisResponseDTO;
import com.infinitaderiva.mapper.AnalisisMapper;
import com.infinitaderiva.model.Libro;
import com.infinitaderiva.model.LibroAnalisis;
import com.infinitaderiva.repository.LibroAnalisisRepository;
import com.infinitaderiva.repository.LibroRepository;

import jakarta.validation.Valid;

@Service
public class LibroAnalisisService {
	
	private final LibroAnalisisRepository libroAnalisisRepo;
	private final LibroRepository libroRepo;
	private final AnalisisMapper analisisMapper;
	

	public LibroAnalisisService(LibroAnalisisRepository libroAnalisisRepo,LibroRepository libroRepo, AnalisisMapper analisisMapper) {
		super();
		this.libroAnalisisRepo = libroAnalisisRepo;
		this.libroRepo = libroRepo;
		this.analisisMapper = analisisMapper;
	}



	public LibroAnalisisResponseDTO obtener(Long id) {
		
		LibroAnalisis analisisResponse = libroAnalisisRepo.findById(id).orElseThrow( ()-> new RuntimeException("Analisis no encontrado"));
		
		LibroAnalisisResponseDTO analisisDTO = new LibroAnalisisResponseDTO();
		
		analisisDTO.setId(analisisResponse.getId());
		analisisDTO.setLibro(analisisResponse.getLibro().getTitulo());
		analisisDTO.setIntroduccionTeorica(analisisResponse.getIntroduccionTeorica());
		analisisDTO.setEjePsicologico(analisisResponse.getEjePsicologico());
		analisisDTO.setSustratoFilosofico(analisisResponse.getSustratoFilosofico());
		analisisDTO.setMapaSensaciones(analisisResponse.getMapaSensaciones());
		analisisDTO.setContextoHistorico(analisisResponse.getContextoHistorico());
		
		
		return analisisDTO;
	}



	public LibroAnalisisResponseDTO crear(@Valid LibroAnalisisRequestDTO analisis) {
		
		Libro libro = libroRepo.findById(analisis.getId()).orElseThrow(() -> new RuntimeException("Libro no encontrado"));
		LibroAnalisisResponseDTO analisisResponseDTO = new LibroAnalisisResponseDTO();
		
		LibroAnalisis analisisEntity = new LibroAnalisis();
		
		analisisEntity.setLibro(libro);
		analisisEntity.setIntroduccionTeorica(analisis.getIntroduccionTeorica());
		analisisEntity.setEjePsicologico(analisis.getEjePsicologico());
		analisisEntity.setMapaSensaciones(analisis.getMapaSensaciones());
		analisisEntity.setSustratoFilosofico(analisis.getSustratoFilosofico());
		analisisEntity.setContextoHistorico(analisis.getContextoHistorico());
		libroAnalisisRepo.save(analisisEntity);
		
		
		analisisResponseDTO.setLibro(analisisEntity.getLibro().getTitulo());
		analisisResponseDTO.setEjePsicologico(analisisEntity.getEjePsicologico());
		analisisResponseDTO.setId(analisisEntity.getId());
		analisisResponseDTO.setSustratoFilosofico(analisisEntity.getSustratoFilosofico());
		analisisResponseDTO.setMapaSensaciones(analisisEntity.getMapaSensaciones());
		analisisResponseDTO.setIntroduccionTeorica(analisisEntity.getIntroduccionTeorica());
		analisisResponseDTO.setContextoHistorico(analisisEntity.getContextoHistorico());
		
	
		
		return analisisResponseDTO;
	}



	public LibroAnalisisResponseDTO actualizar(LibroAnalisisRequestDTO analisis, Long id) {
		
	
	    LibroAnalisis analisisEntity = libroAnalisisRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("El análisis para el libro " + id + " no existe."));

	   
	    analisisEntity.setEjePsicologico(analisis.getEjePsicologico());
	    analisisEntity.setIntroduccionTeorica(analisis.getIntroduccionTeorica());
	    analisisEntity.setMapaSensaciones(analisis.getMapaSensaciones());
	    analisisEntity.setSustratoFilosofico(analisis.getSustratoFilosofico());
        analisisEntity.setContextoHistorico(analisis.getContextoHistorico());
	   
	    libroAnalisisRepo.save(analisisEntity);

	
	    return analisisMapper.toResponseDTO(analisisEntity);
		
		
		
		
	}

}
