import { Routes } from '@angular/router';
import { ShellComponent } from './layout/shell/shell';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { DocumentsComponent } from './pages/documents/documents';

export const routes: Routes = [
    {
        path: '',
        component: ShellComponent,
        children: [
            { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
            { path: 'dashboard', component: DashboardComponent },
            { path: 'documents', component: DocumentsComponent },
            { path: '**', redirectTo: 'dashboard' },
        ],
    },
];