import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DocumentService } from '../../services/document';
import { DocumentDetailResponse, DocumentResponse } from '../../models/document.model';
import { DocumentStatusPipe } from '../../pipes/document-status-pipe';
import { FileSizePipe } from '../../pipes/file-size-pipe';

@Component({
  selector: 'app-documents',
  standalone: true,
  imports: [DocumentStatusPipe, FileSizePipe],
  styleUrl: './documents.css',
  templateUrl: './documents.html',
})
export class DocumentsComponent implements OnInit {
  private readonly documentService = inject(DocumentService);

  readonly documents = signal<DocumentResponse[]>([]);
  readonly selectedDocument = signal<DocumentDetailResponse | null>(null);
  readonly activeMode = signal<'extracted' | 'summary' | null>(null);
  readonly searchQuery = signal('');
  readonly statusFilter = signal('ALL');
  readonly isLoading = signal(false);
  readonly busyDocId = signal<string | null>(null);
  readonly errorBanner = signal<string | null>(null);

  readonly filteredDocuments = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    const status = this.statusFilter();

    return this.documents().filter((doc) => {
      const matchesStatus = status === 'ALL' || doc.status === status;
      const matchesQuery =
        !query ||
        doc.originalFileName.toLowerCase().includes(query) ||
        doc.contentType.toLowerCase().includes(query);
      return matchesStatus && matchesQuery;
    });
  });

  ngOnInit(): void {
    this.loadDocuments();
  }

  loadDocuments(): void {
    this.isLoading.set(true);
    this.errorBanner.set(null);

    this.documentService.getDocuments().subscribe({
      next: (docs) => {
        this.documents.set(docs);
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error(err);
        this.errorBanner.set('Failed to load documents.');
        this.isLoading.set(false);
      },
    });
  }

  viewDocument(id: string): void {
    this.busyDocId.set(id);
    this.errorBanner.set(null);

    this.documentService.getDocumentById(id).subscribe({
      next: (detail) => {
        this.selectedDocument.set(detail);
        this.activeMode.set('extracted');
        this.busyDocId.set(null);
      },
      error: (err) => {
        console.error(err);
        this.errorBanner.set('Failed to fetch extracted text.');
        this.busyDocId.set(null);
      },
    });
  }

  summarizeDocument(id: string): void {
    this.busyDocId.set(id);
    this.errorBanner.set(null);

    // Optimistically show PROCESSING while Spring Boot runs summarization
    this.documents.update((docs) =>
      docs.map((doc) => (doc.id === id ? { ...doc, status: 'PROCESSING' } : doc)),
    );

    this.documentService.summarizeDocument(id).subscribe({
      next: (detail) => {
        this.selectedDocument.set(detail);
        this.activeMode.set('summary');
        this.busyDocId.set(null);
        this.loadDocuments();
      },
      error: (err) => {
        console.error(err);
        this.errorBanner.set('Summarization failed.');
        this.busyDocId.set(null);
        this.loadDocuments();
      },
    });
  }

  downloadDocument(id: string): void {
    window.open(this.documentService.getDownloadUrl(id), '_blank');
  }

  clearViewer(): void {
    this.selectedDocument.set(null);
    this.activeMode.set(null);
  }

  onSearchInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.searchQuery.set(input.value);
  }

  onStatusChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.statusFilter.set(select.value);
  }

  deleteDocument(doc: DocumentResponse): void {
    if (!window.confirm(`Delete "${doc.originalFileName}"? This cannot be undone.`)) {
      return;
    }

    this.busyDocId.set(doc.id);
    this.errorBanner.set(null);

    this.documentService.deleteDocument(doc.id).subscribe({
      next: () => {
        this.documents.update((docs) => docs.filter((d) => d.id !== doc.id));
        if (this.selectedDocument()?.id === doc.id) {
          this.clearViewer();
        }
        this.busyDocId.set(null);
      },
      error: (err) => {
        console.error(err);
        this.errorBanner.set('Failed to delete document.');
        this.busyDocId.set(null);
      },
    });
  }
}
