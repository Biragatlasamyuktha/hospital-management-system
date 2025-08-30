import { Component } from '@angular/core';

@Component({
  selector: 'app-appointment-form',
  template: `
    <div class="container-fluid">
      <div class="d-flex justify-content-between flex-wrap flex-md-nowrap align-items-center pt-3 pb-2 mb-3 border-bottom">
        <h1 class="h2"><i class="fas fa-calendar-plus me-3"></i>New Appointment</h1>
      </div>
      <div class="card shadow">
        <div class="card-body text-center">
          <i class="fas fa-calendar-plus fa-4x text-muted mb-4"></i>
          <h4>Appointment Form</h4>
          <p class="text-muted">This feature is under development.</p>
        </div>
      </div>
    </div>
  `
})
export class AppointmentFormComponent { }
