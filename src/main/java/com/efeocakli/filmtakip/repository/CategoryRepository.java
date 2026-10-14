package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.dto.CategorySummary;
import com.efeocakli.filmtakip.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findFirstByNameIgnoreCase(String name);

    /**
     * Her tür için toplam ve izlenen yapım sayısı (Türler sayfası).
     * Sol dış birleştirme sayesinde boş türler de 0 ile listelenir.
     */
    @Query("""
            select new com.efeocakli.filmtakip.dto.CategorySummary(
                c.id, c.name, c.description,
                count(m),
                count(case when m.watchStatus = com.efeocakli.filmtakip.enums.WatchStatus.IZLENDI then m.id end))
            from Category c left join Media m on m.category = c
            group by c.id, c.name, c.description
            order by c.name
            """)
    List<CategorySummary> findAllSummaries();
}
