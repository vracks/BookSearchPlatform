package com.bsp.booksearch.search;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.List;

@Document(indexName = "books")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Setting(settingPath = "elasticsearch/book-settings.json")
public class BookDocument {

    @Id
    private String id;

    @MultiField(mainField = @Field(type = FieldType.Text, analyzer = "standard"),
            otherFields = {
                    @InnerField(suffix = "suggest", type = FieldType.Search_As_You_Type),
                    @InnerField(suffix = "keyword", type = FieldType.Keyword)
            })
    private String title;

    @Field(type = FieldType.Text)
    private List<String> authors;

    @Field(type = FieldType.Keyword)
    private String isbn;

    @Field(type = FieldType.Text)
    private String description;

    @Field(type = FieldType.Keyword)
    private List<String> genres;

    @Field(type = FieldType.Keyword)
    private String language;

    @Field(type = FieldType.Integer, name = "published_year")
    private Integer publishedYear;

    @Field(type = FieldType.Float, name = "avg_rating")
    private Float avgRating;

    @Field(type = FieldType.Keyword)
    private String publisher;

    @Field(type = FieldType.Keyword, name = "cover_image_url")
    private String coverImageUrl;

    @Field(type = FieldType.Long, name = "db_id")
    private Long dbId;

    @Field(type = FieldType.Keyword, name = "google_books_id")
    private String googleBooksId;
}
