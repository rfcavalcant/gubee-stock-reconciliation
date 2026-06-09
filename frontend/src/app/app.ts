import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

interface NavItem {
  readonly label: string;
  readonly route: string;
  readonly description: string;
}

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class App {
  protected readonly navItems: readonly NavItem[] = [
    {
      label: 'Enviar Evento',
      route: '/events',
      description: 'Publica eventos e destaca o status retornado pelo backend.'
    },
    {
      label: 'Consultar Saldo',
      route: '/balance',
      description: 'Consulta o saldo reconciliado por accountId e sku.'
    },
    {
      label: 'Historico',
      route: '/history',
      description: 'Exibe os movimentos auditaveis da reconciliacao.'
    },
    {
      label: 'Inconsistencias',
      route: '/inconsistencies',
      description: 'Lista pendencias e problemas operacionais registrados.'
    }
  ];
}
