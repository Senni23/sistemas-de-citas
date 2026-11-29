import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SeguroService } from '../../core/services/seguro.service';
import { MiSeguro } from '../../core/models/seguro.model';

@Component({
  selector: 'app-mi-seguro',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mi-seguro.component.html',
})
export class MiSeguroComponent implements OnInit {
  seguro: MiSeguro | null = null;
  pagando = false;
  enviando = false;
  error = '';
  mensaje = '';
  pago = { nombreTarjeta: '', numeroTarjeta: '', vencimiento: '', cvv: '' };

  constructor(private seguroService: SeguroService) {}

  ngOnInit(): void {
    this.cargar();
  }

  confirmarPago(): void {
    this.error = '';
    if (!this.pago.nombreTarjeta || !this.pago.numeroTarjeta || !this.pago.vencimiento || !this.pago.cvv) {
      this.error = 'Completa los datos de la tarjeta (de prueba) para continuar';
      return;
    }
    this.enviando = true;
    this.seguroService.pagarMes('TARJETA_SIMULADA').subscribe({
      next: (mes) => {
        this.enviando = false;
        this.pagando = false;
        this.mensaje = `Pago registrado: tu seguro cubre del ${mes.desde} al ${mes.hasta}.`;
        this.pago = { nombreTarjeta: '', numeroTarjeta: '', vencimiento: '', cvv: '' };
        this.cargar();
      },
      error: (err) => {
        this.enviando = false;
        this.error = err.error?.mensaje ?? 'No se pudo registrar el pago, intenta de nuevo';
      },
    });
  }

  private cargar(): void {
    this.seguroService.mio().subscribe({
      next: (s) => (this.seguro = s),
      error: () => (this.error = 'No se pudo cargar tu seguro'),
    });
  }
}
