import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

interface Testimonio {
  nombre: string;
  texto: string;
  iniciales: string;
}

interface Instalacion {
  nombre: string;
  descripcion: string;
  foto: string;
  encuadre?: string;
}

interface EspecialidadResumen {
  nombre: string;
  icono: string;
}

@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './inicio.component.html',
  styleUrl: './inicio.component.css',
})
export class InicioComponent implements OnInit {
  testimonios: Testimonio[] = [
    {
      nombre: 'Maria Fernanda Garcia Torres',
      iniciales: 'MG',
      texto: 'Desde que empece a atenderme en MEDICENTER, agendar una cita es cuestion de minutos desde el celular. El personal es muy amable y puntual.',
    },
    {
      nombre: 'Carlos Alberto Ramirez Quispe',
      iniciales: 'CR',
      texto: 'Lleve a mi hijo por una consulta de pediatria y la atencion fue rapidisima, sin las esperas de siempre. Totalmente recomendado.',
    },
    {
      nombre: 'Roberto Carlos Flores Chavez',
      iniciales: 'RF',
      texto: 'Me hice mis analisis en el laboratorio de la clinica y tuve mis resultados en el tiempo exacto que me indicaron. Muy profesionales.',
    },
  ];

  salasDeEspera = [
    { nombre: 'Sala de espera de la entrada', foto: 'assets/clinica/sala-espera-1.jpg' },
    { nombre: 'Sala de espera principal', foto: 'assets/clinica/sala-espera-2.jpg' },
  ];

  instalaciones: Instalacion[] = [
    { nombre: 'Laboratorio Clinico', descripcion: 'Analisis de sangre, orina y heces', foto: 'assets/clinica/laboratorio.jpg', encuadre: 'center 30%' },
    { nombre: 'Toma de muestras', descripcion: 'Extraccion de sangre por personal de la clinica', foto: 'assets/clinica/toma-de-muestras.jpg' },
    { nombre: 'Sala de Rayos X', descripcion: 'Equipo para tomar radiografias', foto: 'assets/clinica/rayos-x.jpg' },
    { nombre: 'Imagenologia', descripcion: 'Revision digital de las radiografias', foto: 'assets/clinica/imagenologia.jpg' },
    { nombre: 'Ecografia', descripcion: 'Consultorio con equipo de ecografia', foto: 'assets/clinica/ecografia.jpg' },
    { nombre: 'Sala de observacion', descripcion: 'Camas para observacion y atencion', foto: 'assets/clinica/observacion.jpg' },
  ];

  especialidades: EspecialidadResumen[] = [
    { nombre: 'Medicina General', icono: 'bi-clipboard2-pulse' },
    { nombre: 'Pediatria', icono: 'bi-emoji-smile' },
    { nombre: 'Odontologia', icono: 'bi-emoji-laughing' },
    { nombre: 'Ginecologia', icono: 'bi-gender-female' },
    { nombre: 'Cardiologia', icono: 'bi-heart-pulse' },
    { nombre: 'Dermatologia', icono: 'bi-droplet' },
    { nombre: 'Laboratorio', icono: 'bi-eyedropper' },
    { nombre: 'Enfermeria y Vacunacion', icono: 'bi-bandaid' },
    { nombre: 'Rayos X', icono: 'bi-file-medical' },
  ];

  constructor(private authService: AuthService, private router: Router, private route: ActivatedRoute) {}

  /** Baja hasta una seccion de la misma pagina (un enlace "#..." normal volveria a cargar la ruta raiz). */
  irA(evento: Event, seccion: string): void {
    evento.preventDefault();
    document.getElementById(seccion)?.scrollIntoView({ behavior: 'smooth' });
  }

  ngOnInit(): void {
    // El correo de recuperacion enlaza a "/?restablecer=TOKEN": la raiz siempre existe en el hosting.
    const token = this.route.snapshot.queryParamMap.get('restablecer');
    if (token) {
      this.router.navigate(['/restablecer-password'], { queryParams: { token }, replaceUrl: true });
      return;
    }
    if (this.authService.estaAutenticado()) {
      this.router.navigate([this.authService.rutaInicioSegunRol()]);
    }
  }
}
