package com.infinitaderiva.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.infinitaderiva.model.LibroAnalisis;

@Repository
public interface LibroAnalisisRepository  extends JpaRepository<LibroAnalisis, Long>{

}
