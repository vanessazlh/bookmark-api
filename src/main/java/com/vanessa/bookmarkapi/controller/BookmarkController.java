package com.vanessa.bookmarkapi.controller;

import com.vanessa.bookmarkapi.dto.BookmarkRequest;
import com.vanessa.bookmarkapi.dto.BookmarkResponse;
import com.vanessa.bookmarkapi.service.BookmarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Bookmarks", description = "Bookmark CRUD operations")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @GetMapping
    @Operation(summary = "List all bookmarks (paginated)")
    public ResponseEntity<Page<BookmarkResponse>> listBookmarks(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(bookmarkService.getUserBookmarks(userDetails.getUsername(), pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single bookmark by ID")
    public ResponseEntity<BookmarkResponse> getBookmark(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(bookmarkService.getBookmark(userDetails.getUsername(), id));
    }

    @PostMapping
    @Operation(summary = "Create a new bookmark")
    public ResponseEntity<BookmarkResponse> createBookmark(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BookmarkRequest request) {
        return new ResponseEntity<>(
                bookmarkService.createBookmark(userDetails.getUsername(), request),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing bookmark")
    public ResponseEntity<BookmarkResponse> updateBookmark(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody BookmarkRequest request) {
        return ResponseEntity.ok(bookmarkService.updateBookmark(userDetails.getUsername(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a bookmark")
    public ResponseEntity<Void> deleteBookmark(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        bookmarkService.deleteBookmark(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search bookmarks by keyword")
    public ResponseEntity<Page<BookmarkResponse>> searchBookmarks(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(bookmarkService.searchBookmarks(userDetails.getUsername(), q, pageable));
    }

    @GetMapping("/tag/{tagName}")
    @Operation(summary = "Filter bookmarks by tag")
    public ResponseEntity<Page<BookmarkResponse>> getByTag(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String tagName,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(bookmarkService.getBookmarksByTag(userDetails.getUsername(), tagName, pageable));
    }
}
