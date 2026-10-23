import { Component, OnInit, signal, computed, inject } from "@angular/core";
import { CommonModule } from "@angular/common";
import { ActivatedRoute, RouterLink, Router } from "@angular/router";
import Swal from 'sweetalert2';

export interface Recurso {
  idRecurso: number;
  nombreRecurso: string;
  descRecurso: string;
  categRecurso: string;
  rutaArchivo: string;
  nombreCreador: string;
  descargas: number;
}

@Component({
  selector: 'perfil-usuario',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './perfil.html',
  styleUrl: './perfil.css'
})
export class Perfil implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  usuarioLogeado = signal<string>(localStorage.getItem('currentUser') || 'Invitado');
  esInvitado = computed(() => this.usuarioLogeado() === 'Invitado');

  siguiendoLista = signal<string[]>(['yorch']);

  perfilUsuario = signal<string>('');
  isPerfilPropio = computed(() => this.perfilUsuario().toLowerCase() === this.usuarioLogeado().toLowerCase());

  estaSiguiendo = computed(() => this.siguiendoLista().includes(this.perfilUsuario().toLowerCase()));

  recursosGlobales = signal<Recurso[]>([
    {
      idRecurso: 1,
      nombreRecurso: 'Star Wars Blaster Sound',
      nombreCreador: 'darthvader',
      descRecurso: 'Efecto de sonido de los blaster de los stormtroopers.',
      categRecurso: 'Audio',
      rutaArchivo: 'https://p.turbosquid.com/ts-thumb/8y/Qjszva/KFPYw8cL/blasterfrontright34/png/1548902238/1920x1080/fit_q87/8f6ef028f7a8c86315155ea1894f8595ac973064/blasterfrontright34.jpg',
      descargas: 152333
    },
    {
      idRecurso: 2,
      nombreRecurso: 'Super Mario 64 Textures',
      nombreCreador: 'empanacio.lol',
      descRecurso: 'El paquete de texturas completo del Super Mario 64.',
      categRecurso: 'Textura',
      rutaArchivo: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSN5Fi6HTZKlokBBEzbY1ED9bmQPdLtl5yBviJcafss2WbYEEfBJ21xyLY&s=10',
      descargas: 53002
    },
    {
      idRecurso: 3,
      nombreRecurso: 'Script Fuego Animado',
      nombreCreador: 'yorch',
      descRecurso: 'Un script para animar el fuego de forma realista.',
      categRecurso: 'Scripts',
      rutaArchivo: 'https://images.unsplash.com/photo-1618325508550-951512a1e82d?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8M3x8bGxhbWFzJTIwZGUlMjBmdWVnb3xlbnwwfHwwfHx8MA%3D%3D',
      descargas: 25032
    },
    {
      idRecurso: 4,
      nombreRecurso: 'Doro 3D Model',
      nombreCreador: 'Cults',
      descRecurso: 'dorooooo',
      categRecurso: 'Modelo 3D',
      rutaArchivo: 'https://images.cults3d.com/_PriX-1xpcH0shyC9VZFvlA6NaQ=/516x516/filters:no_upscale()/https://fbi.cults3d.com/uploaders/41970553/illustration-file/3d761aff-1bf7-4f18-a11f-ea986d4dfb8c/untitled.png',
      descargas: 2000000        
    },
    {
      idRecurso: 5,
      nombreRecurso: 'Mario 3D model',
      nombreCreador: 'empanacio.lol',
      descRecurso: 'its a me, mario',
      categRecurso: 'Modelo 3D',
      rutaArchivo: 'https://p.turbosquid.com/ts-thumb/TE/8IcoKi/gp/signature/png/1788748861/1920x1080/fit_q87/1829a3490f11ee02056bbf71c6677c35a38788a4/signature.jpg',
      descargas: 12431        
    },
    {
      idRecurso: 6,
      nombreRecurso: 'Efecto Humo Azul',
      nombreCreador: 'pin',
      descRecurso: 'Humo azul animado, perfecto para animaciones de peleas',
      categRecurso: 'VFX',
      rutaArchivo: 'https://img.magnific.com/vector-gratis/efectos-comicos-nubes-fuego-humo-explosion-bomba-hechizo-magico-explosion-juego-2d-elementos-vfx-explosion-llama-azul-humo-aislado-ilustracion-dibujos-animados-vector-fondo_107791-22504.jpg?semt=ais_hybrid&w=740&q=80',
      descargas: 890        
    },
    {
      idRecurso: 7,
      nombreRecurso: 'aerodinamica de una empanada',
      nombreCreador: 'arr',
      descRecurso: 'empanadas',
      categRecurso: 'Scripts',
      rutaArchivo: 'https://i.redd.it/t2yvanfk0m161.jpg',
      descargas: 12003
    },
    {
      idRecurso: 8,
      nombreRecurso: 'Corona 3D',
      nombreCreador: 'darthvader',
      descRecurso: 'modelo de corona en 3d, para que te sientas que pudiste conquistar polonia.',
      categRecurso: 'Modelo 3D',
      rutaArchivo: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSwfzn7SlQWnmZHzlpmyG2FCVFdErK3cDcCd1oR4KA10eY02IwsgmELWic&s=10',
      descargas: 400000
    }
  ]);

  userAssets = computed(() => 
    this.recursosGlobales().filter(
      r => r.nombreCreador.toLowerCase() === this.perfilUsuario().toLowerCase()
    )
  );

  totalDescargas = computed(() =>
    this.userAssets().reduce((acumulado, asset) => acumulado + asset.descargas, 0)
  );

  totalDescargasFormateado = computed(() => {
    const total = this.totalDescargas();
    if (total >= 1000) {
      return (total / 1000).toFixed(1) + 'k';
    }
    return total.toString();
  });

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const username = params['username'];
      if (username) {
        this.perfilUsuario.set(username);
      } else {
        if (this.esInvitado()) {
          this.router.navigate(['/inventario-dashboard']);
        } else {
          this.usuarioLogeado() && this.perfilUsuario.set(this.usuarioLogeado());
        }
      }
    });
  }

  // Sistema de Donaciones
  donarACreador(creador: string, event?: Event): void {
    if (event) event.stopPropagation();

    if (this.esInvitado()) {
      Swal.fire({
        title: '¡Inicia Sesion o Registrate!',
        text: `Para realizar una donacion a ${creador}, necesitas iniciar sesion o registrarte.`,
        imageUrl: 'https://i.pinimg.com/474x/f3/e0/9b/f3e09b5a5f7e73c23e3a91fbb1a03451.jpg',
        imageWidth: 120,
        imageHeight: 120,
        imageAlt: 'Icono',
        showCancelButton: true,
        confirmButtonColor: '#00d62a',
        cancelButtonColor: '#ef4444',
        confirmButtonText: '🔑 Iniciar Sesión',
        cancelButtonText: 'Cancelar',
        background: '#151f28',
        color: '#ffffff',
        didOpen: (popup) => {
          popup.style.border = '2px solid #ffffff';
          popup.style.borderRadius = '16px';
          popup.style.boxShadow = '0 0 20px rgba(0, 210, 106, 0.25)';
        }
      }).then((result) => {
        if (result.isConfirmed) {
          this.router.navigate(['/login']);
        }
      });
      return;
    }

    Swal.fire({
      title: `Donar a ${creador}`,
      text: 'Selecciona el monto para apoyar al creador:',
      input: 'select',
      inputOptions: {
        '5': '$5 USD - Un Café ☕',
        '10': '$10 USD - Un snack 🍕',
        '25': '$25 USD - Súper Apoyo 🚀'
      },
      inputPlaceholder: 'Selecciona un monto:',
      showCancelButton: true,
      confirmButtonText: 'Proceder al Pago',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#f59e0b',
      background: '#151f28',
      color: '#ffffff',
      didOpen: (popup) => {
        popup.style.border = '2px solid #f59e0b';
        popup.style.borderRadius = '16px';
      }
    }).then((result) => {
      if (result.isConfirmed && result.value) {
        Swal.fire({
          title: '¡Donacion Exitosa!',
          text: `Has donado $${result.value} USD a ${creador}. ¡Gracias por apoyar a los creadores!`,
          icon: 'success',
          background: '#151f28',
          color: '#ffffff'
        });
      }
    });
  }

  // Descargas de Recursos
  descargarRecurso(asset: Recurso): void {
    asset.descargas++;
    
    Swal.fire({
      title: '¡Descarga iniciada!',
      text: `Iniciaste la descarga de ${asset.nombreRecurso}.`,
      icon: 'success',
      timer: 2000,
      showConfirmButton: false,
      background: '#151f28',
      color: '#ffffff'
    });

    if (this.esInvitado()) {
    Swal.fire({
      title: '¡Inicia Sesión o Regístrate!',
      text: `Para poder descargar "${asset.nombreRecurso}", necesitas iniciar sesión o registrarte.`,
      imageUrl: 'https://i.pinimg.com/474x/f3/e0/9b/f3e09b5a5f7e73c23e3a91fbb1a03451.jpg',
      imageWidth: 120,
      imageHeight: 120,
      imageAlt: 'Icono',
      showCancelButton: true,
      confirmButtonColor: '#00d62a',
      cancelButtonColor: '#ef4444',
      confirmButtonText: '🔑 Iniciar Sesión',
      cancelButtonText: 'Cancelar',
      background: '#151f28',
      color: '#ffffff',
      didOpen: (popup) => {
        popup.style.border = '2px solid #ffffff';
        popup.style.borderRadius = '16px';
        popup.style.boxShadow = '0 0 20px rgba(0, 210, 106, 0.25)';
      }
    }).then((result) => {
      if (result.isConfirmed) {
        this.router.navigate(['/login']);
      }
    });
    return;
  }
  }

  // Seguir / Dejar de seguir
  toggleSeguir(): void {
    if (this.esInvitado()) {
      Swal.fire({
        title: '¡Inicia Sesion o Registrate!',
        text: `Para poder seguir a ${this.perfilUsuario()}, necesitaras iniciar sesion o registrarte.`,
        imageUrl: 'https://i.pinimg.com/474x/f3/e0/9b/f3e09b5a5f7e73c23e3a91fbb1a03451.jpg',
        imageWidth: 120,
        imageHeight: 120,
        imageAlt: 'Icono',
        showCancelButton: true,
        confirmButtonColor: '#00d62a',
        cancelButtonColor: '#ef4444',
        confirmButtonText: '🔑 Iniciar Sesión',
        cancelButtonText: 'Cancelar',
        background: '#151f28',
        color: '#ffffff',
        didOpen: (popup) => {
          popup.style.border = '2px solid #ffffff';
          popup.style.borderRadius = '16px';
          popup.style.boxShadow = '0 0 20px rgba(0, 210, 106, 0.25)';
        }
      }).then((result) => {
        if (result.isConfirmed) {
          this.router.navigate(['/login']);
        }
      });
      return;
    }

    const creador = this.perfilUsuario().toLowerCase();

    if (this.estaSiguiendo()) {
      this.siguiendoLista.update(lista => lista.filter(u => u !== creador));
    } else {
      this.siguiendoLista.update(lista => [...lista, creador]);
    }
  }
}