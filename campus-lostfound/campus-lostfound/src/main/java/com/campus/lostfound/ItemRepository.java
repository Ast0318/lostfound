package com.campus.lostfound;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {
    @Query("""
        select i from Item i where i.status = com.campus.lostfound.Item.Status.OPEN
        and (:type = '' or cast(i.type as string) = :type)
        and (:category = '' or i.category = :category)
        and (:color = '' or i.color = :color)
        and (:building = '' or i.building = :building)
        and i.eventDate between :start and :end
        and (:q = '' or lower(i.name) like lower(concat('%', :q, '%'))
             or lower(i.description) like lower(concat('%', :q, '%'))
             or lower(i.detail) like lower(concat('%', :q, '%')))
        order by i.createdAt desc""")
    List<Item> search(@Param("type") String type, @Param("category") String category,
        @Param("color") String color, @Param("building") String building,
        @Param("start") LocalDate start, @Param("end") LocalDate end, @Param("q") String q);

    List<Item> findByOwnerEmailOrderByCreatedAtDesc(String email);
}
