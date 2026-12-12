import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm, NgModel } from '@angular/forms';

import { Auth } from '../../services/auth/auth';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  authService: Auth = inject(Auth);
  
  onSubmit(loginForm: NgForm) {
    console.log('Form submitted:', loginForm.value);
  }
}
