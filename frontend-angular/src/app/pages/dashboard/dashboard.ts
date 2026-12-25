import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DocumentService } from '../../services/document';
import { DocumentResponse } from '../../models/document.model';
import { DocumentStatusPipe } from '../../pipes/document-status-pipe';
import { FileSizePipe } from '../../pipes/file-size-pipe';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, DocumentStatusPipe, FileSizePipe],
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class DashboardComponent implements OnInit {
  private readonly documentService = inject(DocumentService);

  readonly documents = signal<DocumentResponse[]>([]);
  readonly selectedFile = signal<File | null>(null);
  readonly isDragging = signal(false);
  readonly isUploading = signal(false);
  readonly isLoading = signal(false);
  readonly statusMessage = signal<string | null>(null);
  readonly isErrorMessage = signal(false);

  readonly totalCount = computed(() => this.documents().length);
  readonly completedCount = computed(
    () => this.documents().filter((d) => d.status === 'COMPLETED').length,
  );
  readonly processingCount = computed(
    () => this.documents().filter((d) => d.status === 'PROCESSING').length,
  );
  readonly failedCount = computed(
    () => this.documents().filter((d) => d.status === 'FAILED').length,
  );
  readonly recentDocuments = computed(() => this.documents().slice(0, 5));

  ngOnInit(): void {
    this.loadDocuments();
  }

  loadDocuments(): void {
    this.isLoading.set(true);
    this.documentService.getDocuments().subscribe({
      next: (docs) => {
        this.documents.set(docs);
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error(err);
        this.isLoading.set(false);
      },
    });
  }

  onFileInputChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedFile.set(file);
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);
    const file = event.dataTransfer?.files?.[0] ?? null;
    if (file) {
      this.selectedFile.set(file);
    }
  }

  uploadFile(): void {
    const file = this.selectedFile();
    if (!file) {
      this.statusMessage.set('Select a file first.');
      this.isErrorMessage.set(true);
      return;
    }

    this.isUploading.set(true);
    this.statusMessage.set(null);

    this.documentService.uploadDocument(file).subscribe({
      next: (res) => {
        this.isUploading.set(false);
        if (res.documentId === null) {
          this.statusMessage.set(`❌ ${res.message}`);
          this.isErrorMessage.set(true);
        } else {
          this.statusMessage.set(`✅ ${res.message}`);
          this.isErrorMessage.set(false);
          this.selectedFile.set(null);
          this.loadDocuments();
        }
      },
      error: (err) => {
        console.error(err);
        this.isUploading.set(false);
        this.statusMessage.set('❌ Upload failed.');
        this.isErrorMessage.set(true);
      },
    });
  }
}
