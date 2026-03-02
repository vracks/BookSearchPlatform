package com.bsp.booksearch.service;

import com.bsp.booksearch.domain.entity.*;
import com.bsp.booksearch.domain.enums.ReadingStatus;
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
public class ReadingListService {

    private final ReadingListRepository readingListRepository;
    private final ReadingListItemRepository readingListItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public List<ReadingListDto> getUserLists(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return readingListRepository.findByUserId(user.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ReadingListDto> getPublicLists(Long userId) {
        return readingListRepository.findByUserIdAndIsPublicTrue(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ReadingListDto getList(Long id) {
        return mapToDto(readingListRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reading list not found")));
    }

    @Transactional
    public ReadingListDto createList(String username, CreateReadingListRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ReadingList list = ReadingList.builder()
                .user(user)
                .name(request.getName())
                .description(request.getDescription())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
                .build();

        return mapToDto(readingListRepository.save(list));
    }

    @Transactional
    public ReadingListDto updateList(Long id, String username, CreateReadingListRequest request) {
        ReadingList list = readingListRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reading list not found"));

        if (!list.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized to modify this list");
        }

        list.setName(request.getName());
        if (request.getDescription() != null) list.setDescription(request.getDescription());
        if (request.getIsPublic() != null) list.setIsPublic(request.getIsPublic());

        return mapToDto(readingListRepository.save(list));
    }

    @Transactional
    public void deleteList(Long id, String username) {
        ReadingList list = readingListRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reading list not found"));
        if (!list.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized to delete this list");
        }
        readingListRepository.delete(list);
    }

    @Transactional
    public ReadingListItemDto addBookToList(Long listId, String username, AddBookToListRequest request) {
        ReadingList list = readingListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("Reading list not found"));
        if (!list.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }

        if (readingListItemRepository.existsByReadingListIdAndBookId(listId, request.getBookId())) {
            throw new BadRequestException("Book already in list");
        }

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        ReadingListItem item = ReadingListItem.builder()
                .readingList(list)
                .book(book)
                .status(ReadingStatus.valueOf(request.getStatus()))
                .position(list.getItems().size())
                .build();

        item = readingListItemRepository.save(item);
        return mapItemToDto(item);
    }

    @Transactional
    public void removeBookFromList(Long listId, Long bookId, String username) {
        ReadingList list = readingListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("Reading list not found"));
        if (!list.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }

        ReadingListItem item = readingListItemRepository.findByReadingListIdAndBookId(listId, bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not in list"));
        readingListItemRepository.delete(item);
    }

    @Transactional
    public ReadingListItemDto updateItemStatus(Long itemId, String status, String username) {
        ReadingListItem item = readingListItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
        if (!item.getReadingList().getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }
        item.setStatus(ReadingStatus.valueOf(status));
        return mapItemToDto(readingListItemRepository.save(item));
    }

    private ReadingListDto mapToDto(ReadingList list) {
        return ReadingListDto.builder()
                .id(list.getId())
                .name(list.getName())
                .description(list.getDescription())
                .isPublic(list.getIsPublic())
                .createdAt(list.getCreatedAt().toString())
                .items(list.getItems().stream().map(this::mapItemToDto).collect(Collectors.toList()))
                .build();
    }

    private ReadingListItemDto mapItemToDto(ReadingListItem item) {
        BookDto bookDto = BookDto.builder()
                .id(item.getBook().getId())
                .title(item.getBook().getTitle())
                .coverImageUrl(item.getBook().getCoverImageUrl())
                .avgRating(item.getBook().getAvgRating())
                .build();

        return ReadingListItemDto.builder()
                .id(item.getId())
                .book(bookDto)
                .status(item.getStatus().name())
                .position(item.getPosition())
                .addedAt(item.getAddedAt().toString())
                .build();
    }
}
