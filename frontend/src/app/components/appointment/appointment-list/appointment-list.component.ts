import { Component } from '@angular/core';

@Component({
  selector: 'app-appointment-list',
  template: `
    <div class="container-fluid">
      <div class="d-flex justify-content-between flex-wrap flex-md-nowrap align-items-center pt-3 pb-2 mb-3 border-bottom">
        <h1 class="h2"><i class="fas fa-calendar-check me-3"></i>Appointments</h1>
        <div class="btn-toolbar mb-2 mb-md-0">
          <button type="button" class="btn btn-primary">
            <i class="fas fa-plus me-2"></i>New Appointment
          </button>
        </div>
      </div>
      <div class="card shadow">
        <div class="card-body text-center">
          <i class="fas fa-calendar-check fa-4x text-muted mb-4"></i>
          <h4>Appointments Management</h4>
          <p class="text-muted">This feature is under development.</p>
        </div>
      </div>
    </div>
  `
})
export class AppointmentListComponent { }
