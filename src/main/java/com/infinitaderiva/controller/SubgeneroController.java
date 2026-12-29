package com.infinitaderiva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infinitaderiva.dto.SubgeneroRequestDTO;
import com.infinitaderiva.dto.SubgeneroResponseDTO;
import com.infinitaderiva.model.Subgenero;
import com.infinitaderiva.service.SubgeneroService;

@RestController
@RequestMapping("/api/subgenero")
public class SubgeneroController {
	
	SubgeneroService subgeneroService;
	
	
	
	public SubgeneroController(SubgeneroService subgeneroService) {
		super();
		this.subgeneroService = subgeneroService;
	}



	@GetMapping("/all")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<SubgeneroResponseDTO>> listarTodos(){
		
		List<SubgeneroResponseDTO> subgeneros = subgeneroService.listarTodos();
		
		return ResponseEntity.ok(subgeneros);
		
	}
	
	
	@PutMapping("/actualizar/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<SubgeneroResponseDTO> actualizarRegistro(@PathVariable Long id ,@RequestBody SubgeneroRequestDTO subgenero) {
		
		SubgeneroResponseDTO subgeneroActualizado = subgeneroService.actualizarRegistro(id,subgenero);
		
		return ResponseEntity.ok(subgeneroActualizado);
		
	}
	

}
