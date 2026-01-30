package com.escape404.escape404_back.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.escape404.escape404_back.models.Parcours;

public interface ParcoursRepository extends JpaRepository<Parcours, String> {
  
}