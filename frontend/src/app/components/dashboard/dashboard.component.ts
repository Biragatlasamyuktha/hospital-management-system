import { Component, OnInit } from '@angular/core';
import { PatientService } from '../../services/patient.service';
import { AppointmentService } from '../../services/appointment.service';
import { UserService } from '../../services/user.service';
import { Patient } from '../../models/patient.model';
import { Appointment, AppointmentStatus } from '../../models/appointment.model';
import { User, UserRole } from '../../models/user.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  totalPatients = 0;
  totalAppointments = 0;
  todaysAppointments = 0;
  totalDoctors = 0;
  recentPatients: Patient[] = [];
  upcomingAppointments: Appointment[] = [];

  constructor(
    private patientService: PatientService,
    private appointmentService: AppointmentService,
    private userService: UserService
  ) { }

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    // Load total patients
    this.patientService.getAllPatients().subscribe({
      next: (patients) => {
        this.totalPatients = patients.length;
        this.recentPatients = patients.slice(-5).reverse();
      },
      error: (error) => console.error('Error loading patients:', error)
    });

    // Load appointments
    this.appointmentService.getAllAppointments().subscribe({
      next: (appointments) => {
        this.totalAppointments = appointments.length;
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        
        this.todaysAppointments = appointments.filter(app => {
          const appDate = new Date(app.appointmentDate);
          appDate.setHours(0, 0, 0, 0);
          return appDate.getTime() === today.getTime();
        }).length;

        this.upcomingAppointments = appointments
          .filter(app => new Date(app.appointmentDate) > new Date() && app.status !== AppointmentStatus.CANCELLED)
          .sort((a, b) => new Date(a.appointmentDate).getTime() - new Date(b.appointmentDate).getTime())
          .slice(0, 5);
      },
      error: (error) => console.error('Error loading appointments:', error)
    });

    // Load doctors count
    this.userService.getUsersByRole(UserRole.DOCTOR).subscribe({
      next: (doctors) => {
        this.totalDoctors = doctors.length;
      },
      error: (error) => console.error('Error loading doctors:', error)
    });
  }

  getStatusClass(status: AppointmentStatus): string {
    switch (status) {
      case AppointmentStatus.CONFIRMED:
        return 'success';
      case AppointmentStatus.SCHEDULED:
        return 'primary';
      case AppointmentStatus.IN_PROGRESS:
        return 'warning';
      case AppointmentStatus.COMPLETED:
        return 'info';
      case AppointmentStatus.CANCELLED:
        return 'danger';
      case AppointmentStatus.NO_SHOW:
        return 'secondary';
      default:
        return 'secondary';
    }
  }
}
