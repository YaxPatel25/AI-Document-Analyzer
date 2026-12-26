import { Pipe, PipeTransform } from '@angular/core';

const UNITS = ['B', 'KB', 'MB', 'GB', 'TB'] as const;

@Pipe({
  name: 'fileSize',
  standalone: true,
})
export class FileSizePipe implements PipeTransform {
  transform(bytes: number | null | undefined): string {
    if (bytes === null || bytes === undefined || Number.isNaN(bytes)) {
      return '—';
    }
    if (bytes === 0) {
      return '0 B';
    }

    const index = Math.min(
      Math.floor(Math.log(bytes) / Math.log(1024)),
      UNITS.length - 1
    );
    const value = bytes / Math.pow(1024, index);
    return index === 0 ? `${bytes} B` : `${value.toFixed(1)} ${UNITS[index]}`;
  }
}