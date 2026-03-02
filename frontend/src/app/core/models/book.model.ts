export interface Book {
  id: number;
  title: string;
  subtitle?: string;
  isbn10?: string;
  isbn13?: string;
  description?: string;
  coverImageUrl?: string;
  pageCount?: number;
  publishedDate?: string;
  publisher?: string;
  language?: string;
  avgRating?: number;
  ratingCount?: number;
  googleBooksId?: string;
  openLibraryKey?: string;
  authors: Author[];
  genres: string[];
}

export interface Author {
  id?: number;
  name: string;
  bio?: string;
  photoUrl?: string;
}

export interface BookSearchRequest {
  query?: string;
  genres?: string[];
  authors?: string[];
  yearFrom?: number;
  yearTo?: number;
  language?: string;
  minRating?: number;
  maxRating?: number;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDirection?: string;
}

export interface BookSearchResponse {
  books: Book[];
  totalHits: number;
  page: number;
  size: number;
  totalPages: number;
  facets: { [key: string]: FacetEntry[] };
  suggestion?: string;
}

export interface FacetEntry {
  key: string;
  count: number;
}

export interface AutocompleteResponse {
  suggestions: string[];
}
