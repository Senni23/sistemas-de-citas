import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SeguroService } from '../../core/services/seguro.service';
import { Ganancias, PeriodoGanancias } from '../../core/models/seguro.model';

@Component({
  selector: 'app-ganancias',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ganancias.component.html',
})
export class GananciasComponent implements OnInit {
  datos: Ganancias | null = null;
  periodos: { titulo: string; valores: PeriodoGanancias }[] = [];

  constructor(private seguroService: SeguroService) {}

  ngOnInit(): void {
    this.seguroService.ganancias().subscribe((d) => {
      this.datos = d;
      this.periodos = [
        { titulo: 'Este mes', valores: d.esteMes },
        { titulo: 'Acumulado', valores: d.total },
      ];
    });
  }
}
