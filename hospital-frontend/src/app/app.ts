import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HospitalApiService } from './services/hospital-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  activePage = 'Dashboard';

  patients: any[] = [];
  doctors: any[] = [];
  departments: any[] = [];
  appointments: any[] = [];
  slots: any[] = [];

  loading = true;
  errorMessage = '';

  // FORM VISIBILITY
  showPatientForm = false;
  showDoctorForm = false;
  showDepartmentForm = false;
  showSlotForm = false;
  showAppointmentForm = false;

  // EDITING IDS
  editingPatientId: number | null = null;
  editingDoctorId: number | null = null;
  editingDepartmentId: number | null = null;
  editingSlotId: number | null = null;
  editingAppointmentId: number | null = null;

  // FORM DATA
  patientForm: any = this.emptyPatient();
  doctorForm: any = this.emptyDoctor();
  departmentForm: any = this.emptyDepartment();
  slotForm: any = this.emptySlot();
  appointmentForm: any = this.emptyAppointment();

  constructor(private api: HospitalApiService) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  // EMPTY FORMS

  emptyPatient(): any {
    return {
      patientName: '',
      age: null,
      gender: '',
      bloodGroup: '',
      phoneNumber: '',
      email: '',
      address: ''
    };
  }

  emptyDoctor(): any {
    return {
      doctorName: '',
      specialization: '',
      email: '',
      phoneNumber: '',
      qualification: '',
      experience: null,
      departmentId: null,
      active: true
    };
  }

  emptyDepartment(): any {
    return {
      departmentName: '',
      departmentCode: '',
      location: '',
      active: true
    };
  }

  emptySlot(): any {
    return {
      doctorId: null,
      slotDate: '',
      startTime: '',
      endTime: ''
    };
  }

  emptyAppointment(): any {
    return {
      patientId: null,
      slotId: null,
      reason: '',
      status: 'SCHEDULED'
    };
  }

  // LOAD DATA

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';

    let completed = 0;

    const finish = () => {
      completed++;
      if (completed === 5) {
        this.loading = false;
      }
    };

    this.api.getPatients().subscribe({
      next: data => this.patients = data,
      error: () => this.errorMessage = 'Could not load patients.',
      complete: finish
    });

    this.api.getDoctors().subscribe({
      next: data => this.doctors = data,
      error: () => this.errorMessage = 'Could not load doctors.',
      complete: finish
    });

    this.api.getDepartments().subscribe({
      next: data => this.departments = data,
      error: () => this.errorMessage = 'Could not load departments.',
      complete: finish
    });

    this.api.getAppointments().subscribe({
      next: data => this.appointments = data,
      error: () => this.errorMessage = 'Could not load appointments.',
      complete: finish
    });

    this.api.getSlots().subscribe({
      next: data => this.slots = data,
      error: () => this.errorMessage = 'Could not load availability slots.',
      complete: finish
    });
  }

  changePage(page: string): void {
    this.activePage = page;
    this.closeForms();
  }

  closeForms(): void {
    this.showPatientForm = false;
    this.showDoctorForm = false;
    this.showDepartmentForm = false;
    this.showSlotForm = false;
    this.showAppointmentForm = false;
  }

  // DASHBOARD GETTERS

  getLocalDate(): string {
    const d = new Date();

    return d.getFullYear() + '-' +
      String(d.getMonth() + 1).padStart(2, '0') + '-' +
      String(d.getDate()).padStart(2, '0');
  }

  get todayAppointments(): any[] {
    return this.appointments.filter(a =>
      a.appointmentDate === this.getLocalDate() &&
      a.status !== 'CANCELLED'
    );
  }

  get availableSlots(): number {
    return this.slots.filter(s => s.slotStatus === 'AVAILABLE').length;
  }

  get bookedSlots(): number {
    return this.slots.filter(s => s.slotStatus === 'BOOKED').length;
  }

  get activeDoctors(): number {
    return this.doctors.filter(d => d.active === true).length;
  }

  get upcomingAppointments(): any[] {
    return this.appointments
      .filter(a =>
        a.status !== 'CANCELLED' &&
        a.appointmentDate >= this.getLocalDate()
      )
      .sort((a, b) =>
        (a.appointmentDate + a.appointmentTime)
          .localeCompare(b.appointmentDate + b.appointmentTime)
      )
      .slice(0, 5);
  }

  get calendarDays(): any[] {
    const today = new Date();
    const start = new Date(
      today.getFullYear(),
      today.getMonth(),
      today.getDate()
    );

    const days = [];

    for (let i = 0; i < 7; i++) {
      const date = new Date(start);
      date.setDate(start.getDate() + i);

      const dateString =
        date.getFullYear() + '-' +
        String(date.getMonth() + 1).padStart(2, '0') + '-' +
        String(date.getDate()).padStart(2, '0');

      const count = this.appointments.filter(a =>
        a.appointmentDate === dateString &&
        a.status !== 'CANCELLED'
      ).length;

      days.push({
        day: date.toLocaleDateString('en-US', { weekday: 'short' }),
        number: date.getDate(),
        count,
        isToday: i === 0
      });
    }

    return days;
  }

  // PATIENT CRUD

  openPatientForm(): void {
    this.editingPatientId = null;
    this.patientForm = this.emptyPatient();
    this.showPatientForm = true;
  }

  editPatient(p: any): void {
    this.editingPatientId = p.patientId;
    this.patientForm = { ...p };
    this.showPatientForm = true;
  }

  savePatient(): void {
    const id = this.editingPatientId;

    const request = id !== null
      ? this.api.updatePatient(id, this.patientForm)
      : this.api.addPatient(this.patientForm);

    request.subscribe({
      next: () => {
        alert('Patient saved successfully.');
        this.showPatientForm = false;
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not save patient.');
      }
    });
  }

  deletePatient(id: number): void {
    if (!confirm('Delete this patient?')) return;

    this.api.deletePatient(id).subscribe({
      next: () => {
        alert('Patient deleted.');
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not delete patient. They may have existing appointments.');
      }
    });
  }

  // DOCTOR CRUD

  openDoctorForm(): void {
    this.editingDoctorId = null;
    this.doctorForm = this.emptyDoctor();
    this.showDoctorForm = true;
  }

  editDoctor(d: any): void {
    this.editingDoctorId = d.doctorId;

    this.doctorForm = {
      doctorName: d.doctorName,
      specialization: d.specialization,
      email: d.email,
      phoneNumber: d.phoneNumber,
      qualification: d.qualification,
      experience: d.experience,
      departmentId: d.department?.departmentId,
      active: d.active
    };

    this.showDoctorForm = true;
  }

  saveDoctor(): void {
    const id = this.editingDoctorId;

    const payload = {
      doctorName: this.doctorForm.doctorName,
      specialization: this.doctorForm.specialization,
      email: this.doctorForm.email,
      phoneNumber: this.doctorForm.phoneNumber,
      qualification: this.doctorForm.qualification,
      experience: Number(this.doctorForm.experience),
      department: {
        departmentId: Number(this.doctorForm.departmentId)
      },
      active: this.doctorForm.active
    };

    const request = id !== null
      ? this.api.updateDoctor(id, payload)
      : this.api.addDoctor(payload);

    request.subscribe({
      next: () => {
        alert('Doctor saved successfully.');
        this.showDoctorForm = false;
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not save doctor. Check the department and details.');
      }
    });
  }

  deleteDoctor(id: number): void {
    if (!confirm('Delete this doctor?')) return;

    this.api.deleteDoctor(id).subscribe({
      next: () => {
        alert('Doctor deleted.');
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not delete doctor. They may have existing appointments or slots.');
      }
    });
  }

  // DEPARTMENT CRUD

  openDepartmentForm(): void {
    this.editingDepartmentId = null;
    this.departmentForm = this.emptyDepartment();
    this.showDepartmentForm = true;
  }

  editDepartment(d: any): void {
    this.editingDepartmentId = d.departmentId;
    this.departmentForm = { ...d };
    this.showDepartmentForm = true;
  }

  saveDepartment(): void {
    const id = this.editingDepartmentId;

    const request = id !== null
      ? this.api.updateDepartment(id, this.departmentForm)
      : this.api.addDepartment(this.departmentForm);

    request.subscribe({
      next: () => {
        alert('Department saved successfully.');
        this.showDepartmentForm = false;
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not save department.');
      }
    });
  }

  deleteDepartment(id: number): void {
    if (!confirm('Delete this department?')) return;

    this.api.deleteDepartment(id).subscribe({
      next: () => {
        alert('Department deleted.');
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not delete department. Doctors may be assigned to it.');
      }
    });
  }

  // AVAILABILITY CRUD

  openSlotForm(): void {
    this.editingSlotId = null;
    this.slotForm = this.emptySlot();
    this.showSlotForm = true;
  }

  editSlot(s: any): void {
    this.editingSlotId = s.slotId;

    this.slotForm = {
      doctorId: s.doctor?.doctorId,
      slotDate: s.slotDate,
      startTime: s.startTime?.substring(0, 5),
      endTime: s.endTime?.substring(0, 5)
    };

    this.showSlotForm = true;
  }

  saveSlot(): void {
    const id = this.editingSlotId;

    const payload = {
      doctor: {
        doctorId: Number(this.slotForm.doctorId)
      },
      slotDate: this.slotForm.slotDate,
      startTime: this.slotForm.startTime,
      endTime: this.slotForm.endTime,
      slotStatus: 'AVAILABLE'
    };

    const request = id !== null
      ? this.api.updateSlot(id, payload)
      : this.api.addSlot(payload);

    request.subscribe({
      next: () => {
        alert('Availability slot saved successfully.');
        this.showSlotForm = false;
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not save slot. Check the date, time and doctor.');
      }
    });
  }

  deleteSlot(id: number): void {
    if (!confirm('Delete this availability slot?')) return;

    this.api.deleteSlot(id).subscribe({
      next: () => {
        alert('Availability slot deleted.');
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not delete slot. A booked slot cannot be deleted.');
      }
    });
  }

  // APPOINTMENT CRUD

  openAppointmentForm(): void {
    this.editingAppointmentId = null;
    this.appointmentForm = this.emptyAppointment();
    this.showAppointmentForm = true;
  }

  editAppointment(a: any): void {
    this.editingAppointmentId = a.appointmentId;

    this.appointmentForm = {
      patientId: a.patient?.patientId,
      slotId: a.availabilitySlot?.slotId,
      reason: a.reason,
      status: a.status
    };

    this.showAppointmentForm = true;
  }

  get appointmentSlots(): any[] {
    if (this.editingAppointmentId !== null) {
      const current = this.appointments.find(
        a => a.appointmentId === this.editingAppointmentId
      );

      const currentSlotId = current?.availabilitySlot?.slotId;

      return this.slots.filter(s =>
        s.slotStatus === 'AVAILABLE' || s.slotId === currentSlotId
      );
    }

    return this.slots.filter(s => s.slotStatus === 'AVAILABLE');
  }

  saveAppointment(): void {
    const id = this.editingAppointmentId;

    const payload = {
      patient: {
        patientId: Number(this.appointmentForm.patientId)
      },
      availabilitySlot: {
        slotId: Number(this.appointmentForm.slotId)
      },
      reason: this.appointmentForm.reason,
      status: this.appointmentForm.status
    };

    const request = id !== null
      ? this.api.updateAppointment(id, payload)
      : this.api.addAppointment(payload);

    request.subscribe({
      next: () => {
        alert('Appointment saved successfully.');
        this.showAppointmentForm = false;
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not save appointment. The selected slot may already be booked.');
      }
    });
  }

  deleteAppointment(id: number): void {
    if (!confirm('Delete this appointment?')) return;

    this.api.deleteAppointment(id).subscribe({
      next: () => {
        alert('Appointment deleted.');
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not delete appointment.');
      }
    });
  }

  cancelAppointment(a: any): void {
    if (!confirm('Cancel this appointment?')) return;

    const payload = {
      patient: {
        patientId: a.patient.patientId
      },
      availabilitySlot: {
        slotId: a.availabilitySlot.slotId
      },
      reason: a.reason,
      status: 'CANCELLED'
    };

    this.api.updateAppointment(a.appointmentId, payload).subscribe({
      next: () => {
        alert('Appointment cancelled.');
        this.loadDashboard();
      },
      error: e => {
        console.error(e);
        alert('Could not cancel appointment.');
      }
    });
  }
}