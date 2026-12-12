import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { authGuardGuard } from './guards/authGuard/auth-guard-guard';

export const routes: Routes = [
    {
        path: '', redirectTo: 'home', pathMatch: 'full'
    },
    {
        // Eager loading home page as it is default landing page
        path: 'home', component: Home
    },
    {
        // Lazy loading the login page and its component
        path: 'login', loadComponent: () => import('./pages/login/login').then(m => m.Login)
    },
    {
        path: 'restricted',
        loadComponent: () => import('./pages/restricted/restricted').then(m => m.Restricted),
        canActivate: [authGuardGuard]
    }
];
