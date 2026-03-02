import { Pipe, PipeTransform } from '@angular/core';
import { Author } from '../../../core/models/book.model';

@Pipe({ name: 'bookAuthors', standalone: true })
export class BookAuthorsPipe implements PipeTransform {
  transform(authors: Author[]): string {
    if (!authors || authors.length === 0) return '';
    return authors.map(a => a.name).join(', ');
  }
}
