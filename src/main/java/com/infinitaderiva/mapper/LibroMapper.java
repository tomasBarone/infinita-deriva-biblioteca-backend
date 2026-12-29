package com.infinitaderiva.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.infinitaderiva.dto.LibroDTO;
import com.infinitaderiva.dto.LibroResponseDTO;
import com.infinitaderiva.model.Libro;

@Mapper(componentModel = "spring")
public abstract class LibroMapper {

    @Mapping(source = "corriente.nombre", target = "corrienteNombre")
    @Mapping(source = "subgenero.nombre", target = "subgeneroNombre")
    @Mapping(source = "subgenero.genero.nombre", target = "generoNombre")
    public abstract LibroResponseDTO toResponseDTO(Libro libro);

    @Mapping(target = "corriente", ignore = true)
    @Mapping(target = "subgenero", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract Libro toEntity(LibroDTO libroDTO);

    public abstract void updateEntityFromDto(LibroDTO dto, @MappingTarget Libro entity);

    @AfterMapping
    protected void mapearImagenes(Libro libro, @MappingTarget LibroResponseDTO targetDTO) {
        if (libro.getImagenNombre() != null && !libro.getImagenNombre().isBlank()) {
            String urlPortada = normalizarUrl(libro.getImagenNombre());
            targetDTO.setImagenUrl(urlPortada);
        }

        if (libro.getImagenIlustracion() != null && !libro.getImagenIlustracion().isBlank()) {
            String urlIlustracion = normalizarUrl(libro.getImagenIlustracion());
            targetDTO.setImagenIlustracion(urlIlustracion);
        }
    }

    private String normalizarUrl(String url) {
        if (url.startsWith("https:/") && !url.startsWith("https://")) {
            return url.replaceFirst("^https:/([^/])", "https://$1");
        }
        return url;
    }
}