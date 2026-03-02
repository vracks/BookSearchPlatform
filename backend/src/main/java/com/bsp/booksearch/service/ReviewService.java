package com.bsp.booksearch.service;

import com.bsp.booksearch.domain.entity.*;
import com.bsp.booksearch.domain.enums.VoteType;
import com.bsp.booksearch.dto.*;
import com.bsp.booksearch.exception.BadRequestException;
import com.bsp.booksearch.exception.ResourceNotFoundException;
import com.bsp.booksearch.repository.*;
import com.bsp.booksearch.search.BookSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewVoteRepository reviewVoteRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;

    public Page<ReviewDto> getBookReviews(Long bookId, int page, int size, String sortBy, String currentUsername) {
        Sort sort = switch (sortBy != null ? sortBy : "date") {
            case "helpful" -> Sort.by(Sort.Direction.DESC, "upvoteCount");
            case "rating" -> Sort.by(Sort.Direction.DESC, "rating");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        Page<Review> reviews = reviewRepository.findByBookId(bookId, PageRequest.of(page, size, sort));

        User currentUser = currentUsername != null
                ? userRepository.findByUsername(currentUsername).orElse(null)
                : null;

        return reviews.map(review -> mapToDto(review, currentUser));
    }

    public List<ReviewDto> getUserReviews(Long userId) {
        return reviewRepository.findByUserId(userId).stream()
                .map(review -> mapToDto(review, null))
                .collect(Collectors.toList());
    }

    @Transactional
    public ReviewDto createReview(Long bookId, String username, CreateReviewRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (reviewRepository.existsByUserIdAndBookId(user.getId(), bookId)) {
            throw new BadRequestException("You have already reviewed this book");
        }

        Review review = Review.builder()
                .user(user)
                .book(book)
                .rating(request.getRating())
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        review = reviewRepository.save(review);
        updateBookRating(bookId);
        return mapToDto(review, user);
    }

    @Transactional
    public ReviewDto updateReview(Long reviewId, String username, CreateReviewRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!review.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }

        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setContent(request.getContent());

        review = reviewRepository.save(review);
        updateBookRating(review.getBook().getId());
        return mapToDto(review, review.getUser());
    }

    @Transactional
    public void deleteReview(Long reviewId, String username) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (username != null && !review.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Not authorized");
        }
        Long bookId = review.getBook().getId();
        reviewRepository.delete(review);
        updateBookRating(bookId);
    }

    @Transactional
    public ReviewDto voteOnReview(Long reviewId, String username, String voteTypeStr) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        VoteType voteType = VoteType.valueOf(voteTypeStr.toUpperCase());
        var existingVote = reviewVoteRepository.findByUserIdAndReviewId(user.getId(), reviewId);

        if (existingVote.isPresent()) {
            ReviewVote vote = existingVote.get();
            if (vote.getVoteType() == voteType) {
                // Remove vote
                reviewVoteRepository.delete(vote);
                if (voteType == VoteType.UPVOTE) review.setUpvoteCount(review.getUpvoteCount() - 1);
                else review.setDownvoteCount(review.getDownvoteCount() - 1);
            } else {
                // Change vote
                if (vote.getVoteType() == VoteType.UPVOTE) {
                    review.setUpvoteCount(review.getUpvoteCount() - 1);
                    review.setDownvoteCount(review.getDownvoteCount() + 1);
                } else {
                    review.setDownvoteCount(review.getDownvoteCount() - 1);
                    review.setUpvoteCount(review.getUpvoteCount() + 1);
                }
                vote.setVoteType(voteType);
                reviewVoteRepository.save(vote);
            }
        } else {
            ReviewVote vote = ReviewVote.builder()
                    .user(user).review(review).voteType(voteType).build();
            reviewVoteRepository.save(vote);
            if (voteType == VoteType.UPVOTE) review.setUpvoteCount(review.getUpvoteCount() + 1);
            else review.setDownvoteCount(review.getDownvoteCount() + 1);
        }

        review = reviewRepository.save(review);
        return mapToDto(review, user);
    }

    @Async
    public void updateBookRating(Long bookId) {
        Double avgRating = reviewRepository.getAverageRatingByBookId(bookId);
        Integer count = reviewRepository.getReviewCountByBookId(bookId);

        Book book = bookRepository.findById(bookId).orElse(null);
        if (book != null) {
            book.setAvgRating(avgRating != null ? avgRating : 0.0);
            book.setRatingCount(count != null ? count : 0);
            bookRepository.save(book);
            bookService.indexBookToElasticsearch(book);
        }
    }

    private ReviewDto mapToDto(Review review, User currentUser) {
        String userVote = null;
        if (currentUser != null) {
            var vote = reviewVoteRepository.findByUserIdAndReviewId(currentUser.getId(), review.getId());
            if (vote.isPresent()) userVote = vote.get().getVoteType().name();
        }

        return ReviewDto.builder()
                .id(review.getId())
                .bookId(review.getBook().getId())
                .user(UserDto.builder()
                        .id(review.getUser().getId())
                        .username(review.getUser().getUsername())
                        .displayName(review.getUser().getDisplayName())
                        .avatarUrl(review.getUser().getAvatarUrl())
                        .build())
                .rating(review.getRating())
                .title(review.getTitle())
                .content(review.getContent())
                .upvoteCount(review.getUpvoteCount())
                .downvoteCount(review.getDownvoteCount())
                .userVote(userVote)
                .createdAt(review.getCreatedAt().toString())
                .updatedAt(review.getUpdatedAt().toString())
                .build();
    }
}
