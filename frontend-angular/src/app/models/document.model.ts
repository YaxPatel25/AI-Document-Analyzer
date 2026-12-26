export type DocumentStatus = 'UPLOADED' | 'PROCESSING' | 'COMPLETED' | 'FAILED' | string;

export interface UploadResponse {
    documentId: string | null;
    message: string;
}

export interface DocumentResponse {
    id: string;
    originalFileName: string;
    contentType: string;
    fileSize: number;
    uploadedAt: string;
    status: DocumentStatus;
    errorMessage: string | null;
}

export interface DocumentDetailResponse {
    id: string;
    originalFileName: string;
    extractedText: string;
}