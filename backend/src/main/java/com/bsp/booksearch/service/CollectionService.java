package com.bsp.booksearch.service;

import com.bsp.booksearch.domain.entity.*;
import com.bsp.booksearch.dto.*;
import com.bsp.booksearch.exception.BadRequestException;
import com.bsp.booksearch.exception.ResourceNotFoundException;
import com.bsp.booksearch.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final CollectionItemRepository collectionItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public List<CollectionDto> getUserCollections(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return collectionRepository.findByUserId(user.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<CollectionDto> getPublicCollections(Long userId) {
        return collectionRepository.findByUserIdAndIsPublicTrue(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public CollectionDto getCollection(Long id) {
        return mapToDto(collectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found")));
    }

    @Transactional
    public CollectionDto createCollection(String username, CreateCollectionRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Collection collection = Collection.builder()
                .user(user)
                .name(request.getName())
                .description(request.getDescription())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
                .build();

        return mapToDto(collectionRepository.save(collection));
    }

    @Transactional
    public CollectionDto updateCollection(Long id, String username, CreateCollectionRequest request) {
        Collection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found"));
        if (!collection.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }

        collection.setName(request.getName());
        if (request.getDescription() != null) collection.setDescription(request.getDescription());
        if (request.getIsPublic() != null) collection.setIsPublic(request.getIsPublic());

        return mapToDto(collectionRepository.save(collection));
    }

    @Transactional
    public void deleteCollection(Long id, String username) {
        Collection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found"));
        if (!collection.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }
        collectionRepository.delete(collection);
    }

    @Transactional
    public CollectionDto addBookToCollection(Long collectionId, Long bookId, String username) {
        Collection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found"));
        if (!collection.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }
        if (collectionItemRepository.existsByCollectionIdAndBookId(collectionId, bookId)) {
            throw new BadRequestException("Book already in collection");
        }
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        CollectionItem item = CollectionItem.builder()
                .collection(collection).book(book).build();
        collectionItemRepository.save(item);

        return mapToDto(collectionRepository.findById(collectionId).get());
    }

    @Transactional
    public void removeBookFromCollection(Long collectionId, Long bookId, String username) {
        Collection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found"));
        if (!collection.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }
        CollectionItem item = collectionItemRepository.findByCollectionIdAndBookId(collectionId, bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not in collection"));
        collectionItemRepository.delete(item);
    }

    private CollectionDto mapToDto(Collection collection) {
        List<BookDto> books = collection.getItems().stream()
                .map(item -> BookDto.builder()
                        .id(item.getBook().getId())
                        .title(item.getBook().getTitle())
                        .coverImageUrl(item.getBook().getCoverImageUrl())
                        .avgRating(item.getBook().getAvgRating())
                        .build())
                .collect(Collectors.toList());

        return CollectionDto.builder()
                .id(collection.getId())
                .owner(UserDto.builder()
                        .id(collection.getUser().getId())
                        .username(collection.getUser().getUsername())
                        .displayName(collection.getUser().getDisplayName())
                        .build())
                .name(collection.getName())
                .description(collection.getDescription())
                .isPublic(collection.getIsPublic())
                .createdAt(collection.getCreatedAt().toString())
                .books(books)
                .bookCount(books.size())
                .build();
    }
}
