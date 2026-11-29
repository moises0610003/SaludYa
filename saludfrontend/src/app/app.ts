import { CommonModule } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

const API = 'https://saludya-production-bd7b4788.up.railway.app/api';

interface AuthUser {
  token: string;
  tipo: string;
  id: number;
  nombres: string;
  apellidos: string;
  email: string;
  rol: 'ADMIN' | 'PACIENTE';
}
interface Appointment {
  id: number;
  paciente?: string;
  medico: string;
  especialidad: string;
  servicio: string;
  fecha: string;
  hora: string;
  estado: EstadoReserva;
  motivo?: string;
}
interface AdminPatient {
  id: number;
  nombres: string;
  apellidos: string;
  email: string;
  dni: string;
  telefono: string | null;
  fechaNacimiento: string;
  activo: boolean;
}
interface Doctor {
  id: number;
  nombreCompleto: string;
  colegiatura: string;
  especialidad: string;
  especialidadId: number;
  activo: boolean;
}
interface DoctorSchedule {
  diaSemana: number;
  horaInicio: string;
  horaFin: string;
}
interface DoctorScheduleResponse {
  configurado: boolean;
  horarios: DoctorSchedule[];
}
interface DoctorScheduleRow extends DoctorSchedule {
  nombre: string;
  activo: boolean;
}
interface Specialty {
  id: number;
  nombre: string;
}
interface Service {
  id: number;
  nombre: string;
  descripcion: string | null;
  precio: number;
  duracionMin: number;
  especialidadId: number;
  especialidad: string;
  activo: boolean;
}
interface AdminDashboard {
  reservasHoy: number;
  reservasPendientes: number;
  totalPacientes: number;
  serviciosActivos: number;
  medicosActivos: number;
  reservasPorEstado: Record<string, number>;
  reservasPorMes: { mes: string; total: number }[];
  ultimasReservas: Appointment[];
}
type EstadoReserva = 'PENDIENTE' | 'CONFIRMADA' | 'ATENDIDA' | 'CANCELADA';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly changeDetector = inject(ChangeDetectorRef);
  user: AuthUser | null = this.readUser();
  view: 'login' | 'register' | 'patient' | 'admin' = this.user
    ? this.dashboardFor(this.user)
    : 'login';
  adminPage: 'dashboard' | 'appointments' | 'patients' | 'specialties' | 'doctors' | 'services' =
    'dashboard';
  patientPage: 'dashboard' | 'booking' | 'appointments' = 'dashboard';
  busy = false;
  message = '';
  messageError = false;
  userMenuOpen = false;
  loginForm = { email: '', password: '' };
  registerForm = {
    nombres: '',
    apellidos: '',
    email: '',
    password: '',
    dni: '',
    telefono: '',
    fechaNacimiento: '',
  };
  appointments: Appointment[] = [];
  doctors: Doctor[] = [];
  specialties: Specialty[] = [];
  services: Service[] = [];
  adminData: AdminDashboard | null = null;
  adminAppointments: Appointment[] = [];
  adminBusyId: number | null = null;
  adminPatients: AdminPatient[] = [];
  adminPatientBusyId: number | null = null;
  adminDoctors: Doctor[] = [];
  editingSpecialtyId: number | null = null;
  specialtySaving = false;
  specialtyBusyId: number | null = null;
  specialtyForm = { nombre: '' };
  editingDoctorId: number | null = null;
  doctorSaving = false;
  doctorBusyId: number | null = null;
  scheduleDoctor: Doctor | null = null;
  doctorScheduleRows: DoctorScheduleRow[] = [];
  scheduleSaving = false;
  doctorForm = { nombreCompleto: '', colegiatura: '', especialidadId: 0, activo: true };
  adminServices: Service[] = [];
  editingServiceId: number | null = null;
  adminServiceBusyId: number | null = null;
  serviceSaving = false;
  serviceForm = {
    nombre: '',
    descripcion: '',
    precio: null as number | null,
    duracionMin: 30,
    especialidadId: 0,
    activo: true,
  };
  booking = { medicoId: 0, servicioId: 0, fecha: '', hora: '', motivo: '' };
  slots: string[] = [];
  slotsLoading = false;

  ngOnInit(): void {
    if (this.user) this.loadDashboard();
  }

  show(view: 'login' | 'register'): void {
    this.message = '';
    this.view = view;
  }

  selectAdminPage(page: App['adminPage']): void {
    this.adminPage = page;
    this.message = '';
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  selectPatientPage(page: App['patientPage']): void {
    this.patientPage = page;
    this.message = '';
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  login(): void {
    this.busy = true;
    this.message = '';
    this.http.post<AuthUser>(`${API}/auth/login`, this.loginForm).subscribe({
      next: (user) => {
        this.setUser(user);
        this.notice(`¡Bienvenido/a, ${user.nombres}!`);
        this.loadDashboard();
      },
      error: (error) =>
        this.fail(error, 'No se pudo iniciar sesión. Revisa tu correo y contraseña.'),
      complete: () => {
        this.busy = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  register(): void {
    this.busy = true;
    this.message = '';
    this.http.post<AuthUser>(`${API}/auth/registro`, this.registerForm).subscribe({
      next: (user) => {
        this.setUser(user);
        this.notice('Tu cuenta fue creada. ¡Bienvenido/a!');
        this.loadDashboard();
      },
      error: (error) =>
        this.fail(error, 'No se pudo crear la cuenta. Revisa los datos ingresados.'),
      complete: () => {
        this.busy = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  logout(): void {
    localStorage.removeItem('salud-user');
    this.user = null;
    this.view = 'login';
    this.appointments = [];
    this.adminData = null;
    this.adminAppointments = [];
    this.adminPatients = [];
    this.adminServices = [];
    this.specialties = [];
    this.userMenuOpen = false;
    this.message = 'Se cerró tu sesión.';
    window.history.replaceState(null, '', window.location.pathname + window.location.search);
    this.changeDetector.markForCheck();
  }

  toggleUserMenu(): void {
    this.userMenuOpen = !this.userMenuOpen;
  }

  loadDashboard(): void {
    if (!this.user) return;
    if (this.user.rol === 'ADMIN') {
      this.view = 'admin';
      this.loadAdminAppointments();
      this.loadAdminPatients();
      this.loadAdminServices();
      this.loadAdminSpecialties();
      this.loadAdminDoctors();
      this.http
        .get<AdminDashboard>(`${API}/admin/dashboard`, { headers: this.authHeaders() })
        .subscribe({
          next: (data) => {
            this.adminData = data;
            this.changeDetector.markForCheck();
          },
          error: (error) => this.fail(error, 'No se pudo cargar el panel del administrador.'),
        });
      return;
    }
    this.view = 'patient';
    this.http
      .get<Appointment[]>(`${API}/reservas/mias`, { headers: this.authHeaders() })
      .subscribe({
        next: (data) => {
          this.appointments = data;
          this.changeDetector.markForCheck();
        },
        error: (error) => this.fail(error, 'No se pudieron cargar tus citas.'),
      });
    this.http.get<Doctor[]>(`${API}/medicos/activos`, { headers: this.authHeaders() }).subscribe({
      next: (data) => {
        this.doctors = data;
        this.changeDetector.markForCheck();
      },
    });
    this.http.get<Specialty[]>(`${API}/especialidades`, { headers: this.authHeaders() }).subscribe({
      next: (data) => {
        this.specialties = data;
        this.changeDetector.markForCheck();
      },
    });
    this.http
      .get<Service[]>(`${API}/servicios/activos`, { headers: this.authHeaders() })
      .subscribe({
        next: (data) => {
          this.services = data;
          this.changeDetector.markForCheck();
        },
      });
  }

  loadAdminAppointments(): void {
    this.http
      .get<Appointment[]>(`${API}/admin/reservas`, { headers: this.authHeaders() })
      .subscribe({
        next: (data) => {
          this.adminAppointments = data;
          this.changeDetector.markForCheck();
        },
        error: (error) => this.fail(error, 'No se pudieron cargar todas las reservas.'),
      });
  }

  loadAdminPatients(): void {
    this.http
      .get<AdminPatient[]>(`${API}/admin/usuarios`, {
        headers: this.authHeaders(),
        params: { rol: 'PACIENTE' },
      })
      .subscribe({
        next: (patients) => {
          this.adminPatients = patients;
          this.changeDetector.markForCheck();
        },
        error: (error) => this.fail(error, 'No se pudieron cargar los pacientes.'),
      });
  }

  togglePatientStatus(patient: AdminPatient): void {
    this.adminPatientBusyId = patient.id;

    this.http
      .put<AdminPatient>(
        `${API}/admin/usuarios/${patient.id}/activo`,
        { activo: !patient.activo },
        { headers: this.authHeaders() },
      )
      .subscribe({
        next: (updatedPatient) => {
          this.adminPatients = this.adminPatients.map((current) =>
            current.id === updatedPatient.id ? updatedPatient : current,
          );
          this.adminPatientBusyId = null;
          this.notice(
            updatedPatient.activo
              ? 'La cuenta del paciente fue activada.'
              : 'La cuenta del paciente fue desactivada.',
          );
        },
        error: (error) => {
          this.adminPatientBusyId = null;
          this.fail(error, 'No se pudo actualizar la cuenta del paciente.');
        },
      });
  }

  loadAdminServices(): void {
    this.http.get<Service[]>(`${API}/servicios`, { headers: this.authHeaders() }).subscribe({
      next: (services) => {
        this.adminServices = services;
        this.changeDetector.markForCheck();
      },
      error: (error) => this.fail(error, 'No se pudieron cargar los servicios médicos.'),
    });
  }

  loadAdminSpecialties(): void {
    this.http.get<Specialty[]>(`${API}/especialidades`, { headers: this.authHeaders() }).subscribe({
      next: (specialties) => {
        this.specialties = specialties;
        this.changeDetector.markForCheck();
      },
      error: (error) => this.fail(error, 'No se pudieron cargar las especialidades.'),
    });
  }

  loadAdminDoctors(): void {
    this.http.get<Doctor[]>(`${API}/medicos`, { headers: this.authHeaders() }).subscribe({
      next: (doctors) => {
        this.adminDoctors = doctors;
        this.changeDetector.markForCheck();
      },
      error: (error) => this.fail(error, 'No se pudieron cargar los médicos.'),
    });
  }

  editSpecialty(specialty: Specialty): void {
    this.editingSpecialtyId = specialty.id;
    this.specialtyForm = { nombre: specialty.nombre };
    document.getElementById('admin-specialties')?.scrollIntoView({ behavior: 'smooth' });
  }

  cancelSpecialtyEdit(): void {
    this.editingSpecialtyId = null;
    this.specialtyForm = { nombre: '' };
  }

  saveSpecialty(): void {
    const nombre = this.specialtyForm.nombre.trim();
    if (!nombre) {
      this.notice('Escribe el nombre de la especialidad.');
      return;
    }
    const request = this.editingSpecialtyId
      ? this.http.put<Specialty>(
          `${API}/especialidades/${this.editingSpecialtyId}`,
          { nombre },
          { headers: this.authHeaders() },
        )
      : this.http.post<Specialty>(
          `${API}/especialidades`,
          { nombre },
          { headers: this.authHeaders() },
        );
    this.specialtySaving = true;
    request.subscribe({
      next: () => {
        const wasEditing = this.editingSpecialtyId !== null;
        this.specialtySaving = false;
        this.cancelSpecialtyEdit();
        this.notice(wasEditing ? 'Especialidad actualizada.' : 'Especialidad creada.');
        this.loadAdminSpecialties();
      },
      error: (error) => {
        this.specialtySaving = false;
        this.fail(error, 'No se pudo guardar la especialidad.');
      },
    });
  }

  deleteSpecialty(specialty: Specialty): void {
    if (!window.confirm(`¿Eliminar la especialidad «${specialty.nombre}»?`)) return;
    this.specialtyBusyId = specialty.id;
    this.http
      .delete(`${API}/especialidades/${specialty.id}`, { headers: this.authHeaders() })
      .subscribe({
        next: () => {
          this.specialtyBusyId = null;
          this.adminServices = this.adminServices.filter(
            (service) => service.especialidadId !== specialty.id,
          );
          this.adminDoctors = this.adminDoctors.filter(
            (doctor) => doctor.especialidadId !== specialty.id,
          );
          this.notice('Especialidad eliminada.');
          this.loadAdminSpecialties();
        },
        error: (error) => {
          this.specialtyBusyId = null;
          this.fail(error, 'No se puede eliminar: revisa si tiene médicos o servicios asociados.');
        },
      });
  }

  editDoctor(doctor: Doctor): void {
    this.editingDoctorId = doctor.id;
    this.doctorForm = {
      nombreCompleto: doctor.nombreCompleto,
      colegiatura: doctor.colegiatura,
      especialidadId: doctor.especialidadId,
      activo: doctor.activo,
    };
    document.getElementById('admin-doctors')?.scrollIntoView({ behavior: 'smooth' });
  }

  cancelDoctorEdit(): void {
    this.editingDoctorId = null;
    this.doctorForm = { nombreCompleto: '', colegiatura: '', especialidadId: 0, activo: true };
  }

  saveDoctor(): void {
    const { nombreCompleto, colegiatura, especialidadId, activo } = this.doctorForm;
    if (!nombreCompleto.trim() || !colegiatura.trim() || !especialidadId) {
      this.notice('Completa nombre, colegiatura y especialidad del médico.');
      return;
    }
    const payload = {
      nombreCompleto: nombreCompleto.trim(),
      colegiatura: colegiatura.trim(),
      especialidadId,
      activo,
    };
    const request = this.editingDoctorId
      ? this.http.put<Doctor>(`${API}/medicos/${this.editingDoctorId}`, payload, {
          headers: this.authHeaders(),
        })
      : this.http.post<Doctor>(`${API}/medicos`, payload, { headers: this.authHeaders() });
    this.doctorSaving = true;
    request.subscribe({
      next: () => {
        const wasEditing = this.editingDoctorId !== null;
        this.doctorSaving = false;
        this.cancelDoctorEdit();
        this.notice(wasEditing ? 'Médico actualizado.' : 'Médico registrado.');
        this.loadAdminDoctors();
      },
      error: (error) => {
        this.doctorSaving = false;
        this.fail(error, 'No se pudo guardar el médico.');
      },
    });
  }

  toggleDoctorStatus(doctor: Doctor): void {
    this.doctorBusyId = doctor.id;
    const payload = {
      nombreCompleto: doctor.nombreCompleto,
      colegiatura: doctor.colegiatura,
      especialidadId: doctor.especialidadId,
      activo: !doctor.activo,
    };
    this.http
      .put<Doctor>(`${API}/medicos/${doctor.id}`, payload, { headers: this.authHeaders() })
      .subscribe({
        next: (updated) => {
          this.adminDoctors = this.adminDoctors.map((current) =>
            current.id === updated.id ? updated : current,
          );
          this.doctorBusyId = null;
          this.notice(updated.activo ? 'Médico activado.' : 'Médico desactivado.');
        },
        error: (error) => {
          this.doctorBusyId = null;
          this.fail(error, 'No se pudo cambiar el estado del médico.');
        },
      });
  }

  configureDoctorSchedule(doctor: Doctor): void {
    this.scheduleDoctor = doctor;
    this.doctorScheduleRows = [];
    this.http
      .get<DoctorScheduleResponse>(`${API}/admin/medicos/${doctor.id}/agenda`, {
        headers: this.authHeaders(),
      })
      .subscribe({
        next: (response) => {
          const names = ['Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado', 'Domingo'];
          this.doctorScheduleRows = names.map((nombre, index) => {
            const diaSemana = index + 1;
            const schedule = response.horarios.find((item) => item.diaSemana === diaSemana);
            return {
              diaSemana,
              nombre,
              activo: response.configurado ? Boolean(schedule) : true,
              horaInicio: schedule?.horaInicio.slice(0, 5) ?? '08:00',
              horaFin: schedule?.horaFin.slice(0, 5) ?? '18:00',
            };
          });
          document.getElementById('doctor-schedule')?.scrollIntoView({ behavior: 'smooth' });
          this.changeDetector.markForCheck();
        },
        error: (error) => {
          this.scheduleDoctor = null;
          this.fail(error, 'No se pudo cargar la agenda del médico.');
        },
      });
  }

  saveDoctorSchedule(): void {
    if (!this.scheduleDoctor) return;
    const horarios = this.doctorScheduleRows
      .filter((row) => row.activo)
      .map(({ diaSemana, horaInicio, horaFin }) => ({ diaSemana, horaInicio, horaFin }));
    this.scheduleSaving = true;
    this.http
      .put<DoctorScheduleResponse>(
        `${API}/admin/medicos/${this.scheduleDoctor.id}/agenda`,
        horarios,
        { headers: this.authHeaders() },
      )
      .subscribe({
        next: () => {
          this.scheduleSaving = false;
          const name = this.scheduleDoctor?.nombreCompleto ?? 'El médico';
          this.scheduleDoctor = null;
          this.doctorScheduleRows = [];
          this.notice(
            `Agenda de ${name} actualizada. Los pacientes verán estos horarios al reservar.`,
          );
        },
        error: (error) => {
          this.scheduleSaving = false;
          this.fail(
            error,
            'No se pudo guardar la agenda. Revisa que las horas estén entre 08:00 y 18:00.',
          );
        },
      });
  }

  cancelDoctorScheduleEdit(): void {
    this.scheduleDoctor = null;
    this.doctorScheduleRows = [];
  }

  editService(service: Service): void {
    this.editingServiceId = service.id;
    this.serviceForm = {
      nombre: service.nombre,
      descripcion: service.descripcion ?? '',
      precio: service.precio,
      duracionMin: service.duracionMin,
      especialidadId: service.especialidadId,
      activo: service.activo,
    };
    document.getElementById('admin-services')?.scrollIntoView({ behavior: 'smooth' });
  }

  cancelServiceEdit(): void {
    this.editingServiceId = null;
    this.serviceForm = {
      nombre: '',
      descripcion: '',
      precio: null,
      duracionMin: 30,
      especialidadId: 0,
      activo: true,
    };
  }

  saveService(): void {
    const { nombre, descripcion, precio, duracionMin, especialidadId, activo } = this.serviceForm;
    if (!nombre.trim() || precio === null || precio <= 0 || duracionMin < 5 || !especialidadId) {
      this.notice('Completa nombre, precio, duración y especialidad con datos válidos.');
      return;
    }

    const payload = {
      nombre: nombre.trim(),
      descripcion: descripcion.trim(),
      precio,
      duracionMin,
      especialidadId,
      activo,
    };
    const request = this.editingServiceId
      ? this.http.put<Service>(`${API}/servicios/${this.editingServiceId}`, payload, {
          headers: this.authHeaders(),
        })
      : this.http.post<Service>(`${API}/servicios`, payload, { headers: this.authHeaders() });

    this.serviceSaving = true;
    request.subscribe({
      next: () => {
        this.serviceSaving = false;
        this.notice(this.editingServiceId ? 'Servicio actualizado.' : 'Servicio creado.');
        this.cancelServiceEdit();
        this.loadAdminServices();
      },
      error: (error) => {
        this.serviceSaving = false;
        this.fail(error, 'No se pudo guardar el servicio.');
      },
    });
  }

  toggleServiceStatus(service: Service): void {
    this.adminServiceBusyId = service.id;
    const payload = {
      nombre: service.nombre,
      descripcion: service.descripcion ?? '',
      precio: service.precio,
      duracionMin: service.duracionMin,
      especialidadId: service.especialidadId,
      activo: !service.activo,
    };

    this.http
      .put<Service>(`${API}/servicios/${service.id}`, payload, { headers: this.authHeaders() })
      .subscribe({
        next: (updatedService) => {
          this.adminServices = this.adminServices.map((current) =>
            current.id === updatedService.id ? updatedService : current,
          );
          this.adminServiceBusyId = null;
          this.notice(updatedService.activo ? 'Servicio activado.' : 'Servicio desactivado.');
        },
        error: (error) => {
          this.adminServiceBusyId = null;
          this.fail(error, 'No se pudo cambiar el estado del servicio.');
        },
      });
  }

  changeAdminAppointmentStatus(id: number, estado: EstadoReserva): void {
    this.adminBusyId = id;
    this.http
      .put<Appointment>(
        `${API}/admin/reservas/${id}/estado`,
        { estado },
        { headers: this.authHeaders() },
      )
      .subscribe({
        next: () => {
          this.adminBusyId = null;
          this.notice('El estado de la reserva fue actualizado.');
          this.loadDashboard();
        },
        error: (error) => {
          this.adminBusyId = null;
          this.fail(error, 'No se pudo cambiar el estado de la reserva.');
        },
      });
  }

  loadSlots(): void {
    this.slots = [];
    this.booking.hora = '';
    this.slotsLoading = false;
    if (!this.booking.medicoId || !this.booking.fecha) return;
    if (this.booking.fecha < this.minDate) {
      this.notice('La fecha elegida ya pasó. Selecciona hoy o un día futuro.');
      return;
    }
    this.slotsLoading = true;
    this.http
      .get<string[]>(`${API}/reservas/disponibilidad`, {
        params: { medicoId: this.booking.medicoId, fecha: this.booking.fecha },
        headers: this.authHeaders(),
      })
      .subscribe({
        next: (slots) => {
          this.slots = slots;
          this.slotsLoading = false;
          this.changeDetector.markForCheck();
        },
        error: (error) => {
          this.slotsLoading = false;
          this.fail(error, 'No se pudieron consultar los horarios.');
        },
      });
  }

  createAppointment(): void {
    if (this.booking.fecha < this.minDate) {
      this.notice('La fecha elegida ya pasó. Selecciona hoy o un día futuro.');
      return;
    }
    if (
      !this.booking.medicoId ||
      !this.booking.servicioId ||
      !this.booking.fecha ||
      !this.slots.includes(this.booking.hora)
    ) {
      this.notice('Selecciona servicio, profesional, una fecha futura y un horario disponible.');
      return;
    }
    this.busy = true;
    this.http
      .post<Appointment>(`${API}/reservas`, this.booking, { headers: this.authHeaders() })
      .subscribe({
        next: () => {
          this.notice('Tu cita fue reservada correctamente.');
          this.booking = { medicoId: 0, servicioId: 0, fecha: '', hora: '', motivo: '' };
          this.slots = [];
          this.patientPage = 'dashboard';
          this.loadDashboard();
          this.changeDetector.markForCheck();
        },
        error: (error) =>
          this.fail(error, 'No se pudo reservar la cita. Verifica los datos y el horario.'),
        complete: () => {
          this.busy = false;
          this.changeDetector.markForCheck();
        },
      });
  }

  cancelAppointment(id: number): void {
    this.http
      .put<Appointment>(`${API}/reservas/${id}/cancelar`, {}, { headers: this.authHeaders() })
      .subscribe({
        next: () => {
          this.notice('La cita fue cancelada.');
          this.loadDashboard();
          this.changeDetector.markForCheck();
        },
        error: (error) => this.fail(error, 'No se pudo cancelar la cita.'),
      });
  }

  get activeAppointments(): Appointment[] {
    return this.appointments.filter((a) => a.estado !== 'CANCELADA');
  }
  get cancelledAppointments(): Appointment[] {
    return this.appointments.filter((a) => a.estado === 'CANCELADA');
  }
  get upcomingCount(): number {
    return this.activeAppointments.length;
  }
  get today(): string {
    return new Intl.DateTimeFormat('es-PE', { dateStyle: 'full' }).format(new Date());
  }
  get adminPageTitle(): string {
    const titles: Record<App['adminPage'], string> = {
      dashboard: 'Panel general',
      appointments: 'Reservas',
      patients: 'Pacientes',
      specialties: 'Especialidades',
      doctors: 'Médicos',
      services: 'Servicios médicos',
    };
    return titles[this.adminPage];
  }
  get patientPageTitle(): string {
    return this.patientPage === 'booking' ? 'Reservar una cita' : 'Mis citas';
  }
  get selectedDateLabel(): string {
    if (!this.booking.fecha) return '';
    return new Intl.DateTimeFormat('es-PE', {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    }).format(new Date(`${this.booking.fecha}T12:00:00`));
  }
  get minDate(): string {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
  }
  get initials(): string {
    return this.user
      ? `${this.user.nombres[0] ?? ''}${this.user.apellidos[0] ?? ''}`.toUpperCase()
      : 'S';
  }
  get reservationStates(): [string, number][] {
    return Object.entries(this.adminData?.reservasPorEstado ?? {});
  }
  barHeight(value: number): number {
    const max = Math.max(1, ...(this.adminData?.reservasPorMes ?? []).map((item) => item.total));
    return Math.max(8, Math.round((value / max) * 100));
  }
  trackAppointment(_: number, item: Appointment): number {
    return item.id;
  }
  private dashboardFor(user: AuthUser): 'patient' | 'admin' {
    return user.rol === 'ADMIN' ? 'admin' : 'patient';
  }
  private authHeaders(): { Authorization: string } {
    return { Authorization: `Bearer ${this.user?.token ?? ''}` };
  }
  private readUser(): AuthUser | null {
    try {
      return JSON.parse(localStorage.getItem('salud-user') ?? 'null') as AuthUser | null;
    } catch {
      return null;
    }
  }
  private setUser(user: AuthUser): void {
    this.user = user;
    localStorage.setItem('salud-user', JSON.stringify(user));
    this.view = this.dashboardFor(user);
    this.userMenuOpen = false;
    window.history.replaceState(null, '', window.location.pathname + window.location.search);
    this.changeDetector.markForCheck();
  }
  private notice(message: string): void {
    this.message = message;
    this.messageError = false;
    this.changeDetector.markForCheck();
  }
  private fail(error: HttpErrorResponse, fallback: string): void {
    this.busy = false;
    this.messageError = true;
    this.message = error.error?.mensaje ?? error.error?.message ?? fallback;
    this.changeDetector.markForCheck();
  }
}
