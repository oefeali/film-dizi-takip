package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Category icin veri erisim katmani.
 * JpaRepository sayesinde save / findAll / findById / deleteById gibi
 * temel CRUD metotlari hazir gelir (ek kod yazmaya gerek yoktur).
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
