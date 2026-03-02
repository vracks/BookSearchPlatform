package com.bsp.booksearch.search;

import com.bsp.booksearch.dto.*;
import com.bsp.booksearch.repository.BookSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.suggest.response.Suggest;
import org.springframework.stereotype.Service;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.json.JsonData;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookSearchService {

    private final BookSearchRepository bookSearchRepository;
    private final ElasticsearchTemplate elasticsearchTemplate;

    public BookSearchResponse search(BookSearchRequest request) {
        var boolQuery = new BoolQuery.Builder();

        if (request.getQuery() != null && !request.getQuery().isBlank()) {
            boolQuery.must(m -> m.multiMatch(mm -> mm
                    .query(request.getQuery())
                    .fields("title^3", "authors^2", "description", "isbn")
                    .fuzziness("AUTO")
                    .type(TextQueryType.BestFields)
            ));
        }

        // Filters
        if (request.getGenres() != null && !request.getGenres().isEmpty()) {
            boolQuery.filter(f -> f.terms(t -> t
                    .field("genres")
                    .terms(tv -> tv.value(request.getGenres().stream()
                            .map(FieldValue::of)
                            .collect(Collectors.toList())))
            ));
        }

        if (request.getLanguage() != null && !request.getLanguage().isBlank()) {
            boolQuery.filter(f -> f.term(t -> t.field("language").value(request.getLanguage())));
        }

        if (request.getYearFrom() != null || request.getYearTo() != null) {
            boolQuery.filter(f -> f.range(r -> {
                r.field("published_year");
                if (request.getYearFrom() != null) r.gte(JsonData.of(request.getYearFrom()));
                if (request.getYearTo() != null) r.lte(JsonData.of(request.getYearTo()));
                return r;
            }));
        }

        if (request.getMinRating() != null || request.getMaxRating() != null) {
            boolQuery.filter(f -> f.range(r -> {
                r.field("avg_rating");
                if (request.getMinRating() != null) r.gte(JsonData.of(request.getMinRating()));
                if (request.getMaxRating() != null) r.lte(JsonData.of(request.getMaxRating()));
                return r;
            }));
        }

        var queryBuilder = NativeQuery.builder()
                .withQuery(q -> q.bool(boolQuery.build()))
                .withPageable(PageRequest.of(request.getPage(), request.getSize()));

        // Sorting
        if (request.getSortBy() != null) {
            SortOrder order = "desc".equalsIgnoreCase(request.getSortDirection()) ? SortOrder.Desc : SortOrder.Asc;
            queryBuilder.withSort(s -> s.field(f -> f.field(request.getSortBy()).order(order)));
        }

        // Aggregations for facets
        queryBuilder.withAggregation("genres", Aggregation.of(a -> a.terms(t -> t.field("genres").size(20))));
        queryBuilder.withAggregation("languages", Aggregation.of(a -> a.terms(t -> t.field("language").size(20))));

        NativeQuery query = queryBuilder.build();
        SearchHits<BookDocument> searchHits = elasticsearchTemplate.search(query, BookDocument.class);

        List<BookDto> books = searchHits.getSearchHits().stream()
                .map(hit -> mapToDto(hit.getContent()))
                .collect(Collectors.toList());

        // Build facets
        Map<String, List<FacetEntry>> facets = new HashMap<>();
        if (searchHits.hasAggregations()) {
            // Facets are extracted from aggregations - simplified for initial implementation
        }

        long totalHits = searchHits.getTotalHits();
        int totalPages = (int) Math.ceil((double) totalHits / request.getSize());

        // Suggestion (did you mean)
        String suggestion = null;

        return BookSearchResponse.builder()
                .books(books)
                .totalHits(totalHits)
                .page(request.getPage())
                .size(request.getSize())
                .totalPages(totalPages)
                .facets(facets)
                .suggestion(suggestion)
                .build();
    }

    public List<String> autocomplete(String prefix) {
        try {
            var query = NativeQuery.builder()
                    .withQuery(q -> q.matchPhrasePrefix(m -> m
                            .field("title")
                            .query(prefix)
                    ))
                    .withPageable(PageRequest.of(0, 10))
                    .build();

            SearchHits<BookDocument> hits = elasticsearchTemplate.search(query, BookDocument.class);
            return hits.getSearchHits().stream()
                    .map(h -> h.getContent().getTitle())
                    .distinct()
                    .limit(10)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Autocomplete error: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public void indexBook(BookDocument document) {
        bookSearchRepository.save(document);
    }

    public void deleteBook(String id) {
        bookSearchRepository.deleteById(id);
    }

    private BookDto mapToDto(BookDocument doc) {
        return BookDto.builder()
                .id(doc.getDbId())
                .title(doc.getTitle())
                .description(doc.getDescription())
                .coverImageUrl(doc.getCoverImageUrl())
                .publishedDate(doc.getPublishedYear() != null ? String.valueOf(doc.getPublishedYear()) : null)
                .publisher(doc.getPublisher())
                .language(doc.getLanguage())
                .avgRating(doc.getAvgRating() != null ? doc.getAvgRating().doubleValue() : null)
                .googleBooksId(doc.getGoogleBooksId())
                .genres(doc.getGenres())
                .authors(doc.getAuthors() != null ? doc.getAuthors().stream()
                        .map(name -> AuthorDto.builder().name(name).build())
                        .collect(Collectors.toList()) : Collections.emptyList())
                .build();
    }
}
