package com.vanessa.bookmarkapi.service;

import com.vanessa.bookmarkapi.dto.BookmarkRequest;
import com.vanessa.bookmarkapi.dto.BookmarkResponse;
import com.vanessa.bookmarkapi.entity.Bookmark;
import com.vanessa.bookmarkapi.entity.Tag;
import com.vanessa.bookmarkapi.entity.User;
import com.vanessa.bookmarkapi.exception.ResourceNotFoundException;
import com.vanessa.bookmarkapi.repository.BookmarkRepository;
import com.vanessa.bookmarkapi.repository.TagRepository;
import com.vanessa.bookmarkapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<BookmarkResponse> getUserBookmarks(String username, Pageable pageable) {
        User user = findUser(username);
        return bookmarkRepository.findByUserId(user.getId(), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public BookmarkResponse getBookmark(String username, Long bookmarkId) {
        User user = findUser(username);
        Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new ResourceNotFoundException("Bookmark not found with id: " + bookmarkId));

        if (!bookmark.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Bookmark not found with id: " + bookmarkId);
        }
        return toResponse(bookmark);
    }

    @Transactional
    public BookmarkResponse createBookmark(String username, BookmarkRequest request) {
        User user = findUser(username);

        Bookmark bookmark = Bookmark.builder()
                .url(request.getUrl())
                .title(request.getTitle())
                .description(request.getDescription())
                .user(user)
                .tags(new HashSet<>())
                .build();

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<Tag> tags = resolveOrCreateTags(request.getTags());
            tags.forEach(bookmark::addTag);
        }

        return toResponse(bookmarkRepository.save(bookmark));
    }

    @Transactional
    public BookmarkResponse updateBookmark(String username, Long bookmarkId, BookmarkRequest request) {
        User user = findUser(username);
        Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new ResourceNotFoundException("Bookmark not found with id: " + bookmarkId));

        if (!bookmark.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Bookmark not found with id: " + bookmarkId);
        }

        bookmark.setUrl(request.getUrl());
        bookmark.setTitle(request.getTitle());
        bookmark.setDescription(request.getDescription());

        // Clear old tags and set new ones
        new HashSet<>(bookmark.getTags()).forEach(bookmark::removeTag);
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<Tag> tags = resolveOrCreateTags(request.getTags());
            tags.forEach(bookmark::addTag);
        }

        return toResponse(bookmarkRepository.save(bookmark));
    }

    @Transactional
    public void deleteBookmark(String username, Long bookmarkId) {
        User user = findUser(username);
        Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new ResourceNotFoundException("Bookmark not found with id: " + bookmarkId));

        if (!bookmark.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Bookmark not found with id: " + bookmarkId);
        }

        bookmarkRepository.delete(bookmark);
    }

    @Transactional(readOnly = true)
    public Page<BookmarkResponse> searchBookmarks(String username, String query, Pageable pageable) {
        User user = findUser(username);
        return bookmarkRepository.searchByUser(user.getId(), query, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<BookmarkResponse> getBookmarksByTag(String username, String tagName, Pageable pageable) {
        User user = findUser(username);
        return bookmarkRepository.findByUserIdAndTagName(user.getId(), tagName, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<String> getUserTags(String username) {
        User user = findUser(username);
        return tagRepository.findAllByUserId(user.getId())
                .stream()
                .map(Tag::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private Set<Tag> resolveOrCreateTags(Set<String> tagNames) {
        return tagNames.stream()
                .map(name -> name.toLowerCase().trim())
                .map(name -> tagRepository.findByName(name).orElseGet(() -> tagRepository.save(new Tag(name))))
                .collect(Collectors.toSet());
    }

    private BookmarkResponse toResponse(Bookmark bookmark) {
        return BookmarkResponse.builder()
                .id(bookmark.getId())
                .url(bookmark.getUrl())
                .title(bookmark.getTitle())
                .description(bookmark.getDescription())
                .tags(bookmark.getTags().stream().map(Tag::getName).collect(Collectors.toSet()))
                .createdAt(bookmark.getCreatedAt())
                .updatedAt(bookmark.getUpdatedAt())
                .build();
    }
}
