import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { PatientService } from '../../../services/patient.service';
import { Patient, Gender } from '../../../models/patient.model';

@Component({
  selector: 'app-patient-form',
  templateUrl: './patient-form.component.html',
  styleUrls: ['./patient-form.component.css']
})
export class PatientFormComponent implements OnInit {
  patientForm: FormGroup;
  isEditing = false;
  patientId: number | null = null;
  loading = false;
  genders = Object.values(Gender);
  bloodGroups = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

  constructor(
    private fb: FormBuilder,
    private patientService: PatientService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.patientForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.maxLength(50)]],
      lastName: ['', [Validators.required, Validators.maxLength(50)]],
      dateOfBirth: ['', Validators.required],
      gender: ['', Validators.required],
      phone: ['', [Validators.maxLength(15)]],
      email: ['', [Validators.email, Validators.maxLength(100)]],
      address: ['', [Validators.maxLength(200)]],
      bloodGroup: [''],
      medicalHistory: ['', [Validators.maxLength(500)]],
      allergies: ['', [Validators.maxLength(500)]],
      emergencyContact: ['', [Validators.maxLength(20)]],
      emergencyContactName: ['', [Validators.maxLength(50)]]
    });
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.isEditing = true;
        this.patientId = +params['id'];
        this.loadPatient(this.patientId);
      }
    });
  }

  loadPatient(id: number): void {
    this.loading = true;
    this.patientService.getPatientById(id).subscribe({
      next: (patient) => {
        this.patientForm.patchValue({
          ...patient,
          dateOfBirth: patient.dateOfBirth ? new Date(patient.dateOfBirth).toISOString().split('T')[0] : ''
        });
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading patient:', error);
        this.loading = false;
        alert('Error loading patient data');
        this.router.navigate(['/patients']);
      }
    });
  }

  onSubmit(): void {
    if (this.patientForm.valid) {
      this.loading = true;
      const formData = { ...this.patientForm.value };
      
      // Convert date string to Date object
      if (formData.dateOfBirth) {
        formData.dateOfBirth = new Date(formData.dateOfBirth);
      }

      const patient: Patient = formData;

      if (this.isEditing && this.patientId) {
        this.patientService.updatePatient(this.patientId, patient).subscribe({
          next: () => {
            this.loading = false;
            alert('Patient updated successfully!');
            this.router.navigate(['/patients']);
          },
          error: (error) => {
            console.error('Error updating patient:', error);
            this.loading = false;
            alert('Error updating patient. Please try again.');
          }
        });
      } else {
        this.patientService.createPatient(patient).subscribe({
          next: () => {
            this.loading = false;
            alert('Patient created successfully!');
            this.router.navigate(['/patients']);
          },
          error: (error) => {
            console.error('Error creating patient:', error);
            this.loading = false;
            alert('Error creating patient. Please try again.');
          }
        });
      }
    }
  }

  cancel(): void {
    this.router.navigate(['/patients']);
  }

  get f() {
    return this.patientForm.controls;
  }
}
