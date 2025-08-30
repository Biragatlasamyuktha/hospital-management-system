export interface Patient {
  id?: number;
  firstName: string;
  lastName: string;
  dateOfBirth: Date;
  gender: Gender;
  phone?: string;
  email?: string;
  address?: string;
  bloodGroup?: string;
  medicalHistory?: string;
  allergies?: string;
  emergencyContact?: string;
  emergencyContactName?: string;
  createdAt?: Date;
  updatedAt?: Date;
}

export enum Gender {
  MALE = 'MALE',
  FEMALE = 'FEMALE',
  OTHER = 'OTHER'
}
