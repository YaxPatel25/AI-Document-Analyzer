import { Pipe, PipeTransform } from '@angular/core';
import { DocumentStatus } from '../models/document.model';

const STATUS_LABELS: Record<string, string> = {
  UPLOADED: 'Uploaded',
  PROCESSING: 'Processing...',
  COMPLETED: 'Completed',
  FAILED: 'Failed',
};

@Pipe({
  name: 'documentStatus',
  standalone: true,
})

export class DocumentStatusPipe implements PipeTransform {
  transform(status: DocumentStatus | null | undefined): string {
    if (!status) {
      return 'Unknown';
    }
    return STATUS_LABELS[status] ?? status;
  }
}