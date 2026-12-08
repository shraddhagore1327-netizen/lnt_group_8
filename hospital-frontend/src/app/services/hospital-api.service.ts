import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class HospitalApiService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // Patients
  getPatients(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/patients`);
  }

  addPatient(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/patients`, data);
  }

  updatePatient(id: number, data: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/patients/${id}`, data);
  }

  deletePatient(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/patients/${id}`);
  }

  // Doctors
  getDoctors(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/doctors`);
  }

  addDoctor(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/doctors`, data);
  }

  updateDoctor(id: number, data: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/doctors/${id}`, data);
  }

  deleteDoctor(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/doctors/${id}`);
  }

  // Departments
  getDepartments(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/departments`);
  }

  addDepartment(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/departments`, data);
  }

  updateDepartment(id: number, data: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/departments/${id}`, data);
  }

  deleteDepartment(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/departments/${id}`);
  }

  // Appointments
  getAppointments(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/appointments`);
  }

  addAppointment(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/appointments`, data);
  }

  updateAppointment(id: number, data: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/appointments/${id}`, data);
  }

  deleteAppointment(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/appointments/${id}`);
  }

  // Availability Slots
  getSlots(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/availability-slots`);
  }

  addSlot(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/availability-slots`, data);
  }

  updateSlot(id: number, data: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/availability-slots/${id}`, data);
  }

  deleteSlot(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/availability-slots/${id}`);
  }
}