package com.infinitaderiva.mapper;

import org.mapstruct.Mapper;

import com.infinitaderiva.dto.SubgeneroResponseDTO;
import com.infinitaderiva.model.Subgenero;

@Mapper(componentModel = "spring")
public class SubgeneroMapper {
	
	
	public SubgeneroResponseDTO toResponseDTO(Subgenero subgenero) {
		
		SubgeneroResponseDTO subgeneroDTO = new SubgeneroResponseDTO();
		
		subgeneroDTO.setNombre(subgenero.getNombre());
		subgeneroDTO.setDescripcion(subgenero.getDescripcion());
		subgeneroDTO.setGeneroNombre(subgenero.getGenero().getNombre());
		subgeneroDTO.setId(subgenero.getId());
		
		return subgeneroDTO;
		
	}
	
	

}
