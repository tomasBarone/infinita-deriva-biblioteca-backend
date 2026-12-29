package com.infinitaderiva.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.Mapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.infinitaderiva.dto.CorrienteResponseDTO;
import com.infinitaderiva.dto.LibroDTO;
import com.infinitaderiva.dto.LibroResponseDTO;
import com.infinitaderiva.exception.GlobalExceptionHandler;
import com.infinitaderiva.model.Libro;
import com.infinitaderiva.service.LibroService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/libros")
@Tag(name = "Libros", description = "Operaciones relacionadas con la gestión de libros")
public class LibroController {
	
    
	private final LibroService libroService;
	
	

	public LibroController(LibroService libroService) {
		super();
		this.libroService = libroService;
		
	}
	
	

	//POST: Crear un Libro
	@PostMapping("/crear")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<LibroResponseDTO> crearLibro(@Valid @RequestBody LibroDTO libroDTO){
		
		
		
		LibroResponseDTO nuevoLibro = libroService.guardarLibro(libroDTO);
		return new ResponseEntity<>(nuevoLibro, HttpStatus.CREATED);
		
	}
	
	
	// Endpoint especial (Para crear incluyendo el archivo binario)
	@PostMapping(value = "/con-foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<LibroResponseDTO> crearLibroConFoto(
	        @RequestPart("libro") LibroDTO dto,
	        @RequestPart("imagen") MultipartFile imagen,
	        @RequestPart(value = "imagenIlustracion", required = false) MultipartFile imagenIlustracion) {
	    
	    return ResponseEntity.ok(libroService.guardarLibroConImagen(dto, imagen, imagenIlustracion));
	}
	
	
	//GET: Obtener todos
	@GetMapping("/all")
	public ResponseEntity<Page<LibroResponseDTO>> listarLibros(@ParameterObject @PageableDefault(page = 0, size = 10, sort = "titulo")Pageable pageable){
		
		return ResponseEntity.ok(libroService.obtenerTodos(pageable));
		
		
	}
	
	
	
	
	
	@GetMapping("/{id}")
	public ResponseEntity<LibroResponseDTO> getById(@Valid @PathVariable Long id) {
		
		LibroResponseDTO libro = libroService.obtenerPorId(id);
		
		return ResponseEntity.ok(libro);
		
	}
	
	
	//Buscar libro por autor o titulo o año de publicacion
	@GetMapping("/buscar")
	public ResponseEntity<List<LibroResponseDTO>> buscar(
			@RequestParam(required = false) String query, //  Parámetro unificado para la barra de búsqueda
	        @RequestParam(required = false) String autor,
	        @RequestParam(required = false) String titulo,
	        @RequestParam(required = false) Integer anioPublicacion) {

	    // 1. Si viene una búsqueda general desde el SearchOverlay (título o autor)
	    if (query != null && !query.isBlank()) {
	        return ResponseEntity.ok(libroService.buscarGlobal(query));
	    }

	    // 2. Filtros específicos por parámetro (para búsquedas avanzadas si hiciera falta)
	    if (autor != null) {
	        return ResponseEntity.ok(libroService.obtenerPorAutor(autor));
	    } 
	    if (titulo != null) {
	        return ResponseEntity.ok(libroService.buscarLibrosPorTitulo(titulo));
	    }
	    if (anioPublicacion != null) {
	        return ResponseEntity.ok(libroService.buscarPorAnio(anioPublicacion));
	    }

	    return ResponseEntity.ok(List.of()); // Retorna lista vacía en lugar de 404 para no romper el front
	}
	
	

	
	
	@PutMapping(value = "/actualizar/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<LibroResponseDTO> updateBookWithPhoto(@PathVariable Long id, @RequestPart("libro") @Valid LibroDTO nuevoLibro,
			@RequestPart(name="imagen", required = false) MultipartFile imagen,  @RequestPart(value = "imagenIlustracion", required = false) MultipartFile imagenIlustracion){
		
		
		
		LibroResponseDTO libroActualizado = libroService.actualizar(id, nuevoLibro,imagen,imagenIlustracion);
		
	    return ResponseEntity.ok(libroActualizado);
	}
	
	
	//Eliminar libro
	@DeleteMapping("/eliminar/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Libro> deleteBook(@PathVariable Long id){
		
		 libroService.eliminar(id);
		
		 return ResponseEntity.noContent().build();
		
		
	}
	
	
	/*
	//Buscar libro por categoria y año
	@GetMapping("/buscar/categoria")
	public ResponseEntity<List<LibroResponseDTO>> listarPorCategoriaYanio(@RequestParam String categoria,@RequestParam int anio){
		
		
		List<LibroResponseDTO> libros = libroService.buscarPorCategoriaYanio(categoria,anio);
		
		return ResponseEntity.ok(libros);
	}*/
	
	
	
	//Filtrar busqueda para encontrar libros de una categoria determinada en rango de años
	@GetMapping("/filtrar-avanzado")
	public ResponseEntity<Page<LibroResponseDTO>> filtrarLibros(
			@RequestParam(required = false) String query,
	        @RequestParam(required = false) Integer anioInicio,
	        @RequestParam(required = false) Integer anioFin,
	        Pageable pageable) {
	    
	    Page<LibroResponseDTO> libros = libroService.filtrarAvanzado( query,anioInicio, anioFin, pageable);
	    return ResponseEntity.ok(libros);
	}
	
	
	
	@GetMapping("/movimiento/{movimientoId}")
	public ResponseEntity<Page<LibroResponseDTO>> listarPorMovimiento(@PathVariable Long movimientoId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
	    
		int safeSize = Math.min(Math.max(size, 1), 50);
	   
		Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by("id").ascending());
	    Page<LibroResponseDTO> libros = libroService.buscarPorMovimiento(movimientoId, pageable);
	    return ResponseEntity.ok(libros);
	}
	
	

}
