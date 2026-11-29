import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SeguroService } from '../../core/services/seguro.service';
import { Afiliados } from '../../core/models/seguro.model';

@Component({
  selector: 'app-seguros',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './seguros.component.html',
})
export class SegurosComponent implements OnInit {
  datos: Afiliados | null = null;

  constructor(private seguroService: SeguroService) {}

  ngOnInit(): void {
    this.seguroService.afiliados().subscribe((d) => (this.datos = d));
  }
}
