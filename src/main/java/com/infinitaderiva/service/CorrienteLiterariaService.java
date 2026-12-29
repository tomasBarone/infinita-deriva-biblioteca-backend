package com.infinitaderiva.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.infinitaderiva.dto.CorrienteRequestDTO;
import com.infinitaderiva.dto.CorrienteResponseDTO;
import com.infinitaderiva.mapper.CorrienteLiterariaMapper;
import com.infinitaderiva.model.CorrienteLiteraria;
import com.infinitaderiva.repository.CorrienteRepository;

@Service
public class CorrienteLiterariaService {
	
	CorrienteRepository corrienteRepository;
	CorrienteLiterariaMapper corrienteMapper;
	
	

	public CorrienteLiterariaService(CorrienteRepository corrienteRepository, CorrienteLiterariaMapper corrienteMapper) {
		super();
		this.corrienteRepository = corrienteRepository;
		this.corrienteMapper = corrienteMapper;
	}


	public List<CorrienteResponseDTO> listarTodos() {
    
		List<CorrienteLiteraria> corrientes = corrienteRepository.findAll();
        
        return corrientes.stream()
                .map(corrienteMapper::toResponseDTO) // Mapea a ID y Nombre
                .toList();
    }
	

	public Object guardar(CorrienteLiteraria movimiento) {
		// TODO Auto-generated method stub
		return null;
	}


	public CorrienteResponseDTO actualizar(Long id, CorrienteRequestDTO corrienteRequest) {
		
		CorrienteLiteraria corriente = corrienteRepository.findById(id).orElseThrow(() -> new RuntimeException("Corriente no encontrada"));
		CorrienteResponseDTO corrienteResponse = new CorrienteResponseDTO();
		
		corriente.setNombre(corrienteRequest.getNombre());
		corriente.setCaracteristicas(corrienteRequest.getCaracteristicas());
		corriente.setDescripcion(corrienteRequest.getDescripcion());
		corriente.setFundamentos(corrienteRequest.getFundamentos());
		corriente.setPeriodo(corrienteRequest.getPeriodo());
		
		corrienteRepository.save(corriente);
		
		corrienteResponse.setNombre(corrienteRequest.getNombre());
		corrienteResponse.setCaracteristicas(corrienteRequest.getCaracteristicas());
		corrienteResponse.setDescripcion(corrienteRequest.getDescripcion());
		corrienteResponse.setFundamentos(corrienteRequest.getFundamentos());
		corrienteResponse.setPeriodo(corrienteRequest.getPeriodo());
		
		return corrienteResponse;
		
		

	}

}
