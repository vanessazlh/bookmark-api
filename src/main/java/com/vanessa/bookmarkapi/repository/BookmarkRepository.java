package com.vanessa.bookmarkapi.repository;

import com.vanessa.bookmarkapi.entity.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    Page<Bookmark> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT b FROM Bookmark b WHERE b.user.id = :userId " +
           "AND (LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(b.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Bookmark> searchByUser(@Param("userId") Long userId,
                                @Param("query") String query,
                                Pageable pageable);

    @Query("SELECT b FROM Bookmark b JOIN b.tags t " +
           "WHERE b.user.id = :userId AND LOWER(t.name) = LOWER(:tagName)")
    Page<Bookmark> findByUserIdAndTagName(@Param("userId") Long userId,
                                          @Param("tagName") String tagName,
                                          Pageable pageable);
}
