import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

export interface LoginRequest {
    username: string;
    password: string;
}

export interface LoginResponse {
    message: string;
    accessToken: string | null;
}

export interface RefreshResponse {
    message: string;
    accessToken: string | null;
}

@Service()

export class Auth {
    private readonly baseUrl: string = 'http://localhost:8080/api/v1';
    private readonly http: HttpClient = inject(HttpClient);

    private accessToken: string | null = null;

    login(loginRequest: LoginRequest): Observable<LoginResponse> {
        return this.http.post<LoginResponse>(
            `${this.baseUrl}/auth/login`, 
            loginRequest,
            {
                headers: {
                    'X-Skip-Auth': 'true'
                },
                withCredentials: true
            });
    }

    refreshAccessToken(): Observable<RefreshResponse> {
        return this.http.post<RefreshResponse>(
            `${this.baseUrl}/auth/refresh`,
            {},
            {
                headers: {
                    'X-Skip-Auth': 'true'
                },
                withCredentials: true
            }
        );
    }

    logout(): void {
        this.clearAccessToken();
    }

    isAuthenticated(): boolean {
        const accessToken = this.getAccessToken();

        if(!accessToken) {
            return false;
        }

        // fetch access token and see if it is valid. If valid, return true, else return false.
        const tokenParts = accessToken.split('.');
        
        if(tokenParts.length !== 3) {
            // Invalid token format
            return false;
        }

        try {
            const payload = JSON.parse(atob(tokenParts[1]));
            return payload.exp > Math.floor(Date.now() / 1000);
        }
        catch (error) {
            // If parsing the token fails then also we consider token as invalid and return false.
            return false;
        }
    }

    getAccessToken(): string | null {
        return this.accessToken;
    }

    storeAccessToken(token: string): void {
        this.accessToken = token;
    }

    clearAccessToken(): void {
        this.accessToken = null;
    }
}
