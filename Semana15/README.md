# AvisosCampus

**Autor:** Gutierrez Duran Juan Diego Gilmer · Programación en Móviles · Tecsup · Semana 15

## Descripción

AvisosCampus es una app Android que muestra notificaciones y escucha lo que pasa en el celular. Un botón muestra un aviso, otro programa un recordatorio que llega a los 10 segundos con cuenta regresiva, y un switch permite avisar cuando el usuario activa o desactiva el modo avión. Todo queda anotado en un historial.

**Tecnología:** Kotlin · Jetpack Compose · Material 3 · notificaciones locales · BroadcastReceiver · corrutinas.
**Patrón:** MVVM + Repository (interface). Usa solo datos ficticios.

## Estructura de paquetes

```
com.gutierrez.avisoscampus/
├── AvisosApp.kt                  Application: crea el canal
├── MainActivity.kt               Punto de entrada: arma Repository, Factory y ViewModel
├── model/
│   └── Modelos.kt                Aviso, Origen, PermisoUi
├── data/
│   └── AvisosRepository.kt       interface + AvisosRepositoryMemoria
├── notificacion/
│   └── Notificador.kt            canal, permiso y mostrar (PendingIntent)
├── receiver/
│   └── ModoAvionReceiver.kt      BroadcastReceiver del modo avión
├── viewmodel/
│   ├── AvisosViewModel.kt        estado, recordatorio y eventos
│   └── AvisosViewModelFactory.kt
└── ui/
    ├── PantallaAvisos.kt         pantalla con las tarjetas
    ├── HistorialAvisos.kt        tarjeta del historial
    └── theme/
```

## Arquitectura MVVM + Repository

```
View (PantallaAvisos)
  |  eventos: botones, switch                  ^ collectAsState()
  v                                            |
ViewModel (AvisosViewModel) --- StateFlow (avisos, permiso, faltan, mensaje...) --->
  |  registra el aviso                         | emite: eventos (SharedFlow<Aviso>)
  v                                            v
AvisosRepository (interface)            View recibe el evento y llama a
  -> AvisosRepositoryMemoria            Notificador.mostrar(context, aviso)
```

El ViewModel decide qué avisar y lo anota en el Repository; después emite un evento. La pantalla, que sí tiene `Context`, lo recibe y llama al `Notificador`. Así el ViewModel nunca toca el sistema de notificaciones.

## Capturas

| Canal «Avisos» en Ajustes                    | Cuadro de permiso                                |
|----------------------------------------------|--------------------------------------------------|
| ![Canal](docs/capturas/01-canal-avisos.jpeg) | ![Permiso](docs/capturas/02-cuadro-permiso.jpeg) |

**1. Notificación en el panel** (el botón dos veces genera dos notificaciones distintas)

![Notificación](docs/capturas/03-notificacion-panel.jpeg)

**2. Recordatorio con cuenta regresiva**

![Recordatorio](docs/capturas/04-recordatorio.jpeg)

**3. Modo avión e historial** (con el switch activado, cada cambio genera un aviso; lo más reciente arriba)

![Modo avión e historial](docs/capturas/05-modo-avion-historial.jpeg)

**4. Permiso denegado** (mensaje de error y botón Abrir ajustes; la app no se cierra)

![Permiso denegado](docs/capturas/06-permiso-denegado.jpeg)

## Para pensar

**1. ¿Por qué una notificación necesita un canal y un permiso? ¿Qué pasa si falta cada uno?**
Desde Android 8 el canal agrupa las notificaciones por categoría para que el usuario controle sonido e importancia de cada una; si falta, la notificación no se muestra. Desde Android 13 el permiso POST_NOTIFICATIONS deja que el usuario decida si la app puede avisarle; si falta, notify no muestra nada, aunque el canal exista.

**2. ¿Por qué el ViewModel emite un evento y no muestra la notificación él mismo?**
Porque mostrar una notificación requiere Context y el sistema, y el ViewModel no debe conocerlos: sobrevive a la rotación y un Context de Activity filtraría memoria. Emitiendo un evento, el ViewModel decide qué avisar y la pantalla lo ejecuta. Además se puede probar sin Android.

**3. ¿Qué pasa si usas el mismo id en dos notificaciones?**
La segunda reemplaza a la primera: solo se ve una. Por eso se usa el id del aviso, que es distinto para cada uno.

**4. ¿Por qué onReceive debe ser corto y por qué hay que quitar el receptor al salir?**
onReceive corre en el hilo principal. Si tarda demasiado, la app se congela y Android puede mostrar el error "La aplicación no responde" (ANR). El receptor se quita con unregisterReceiver en onDispose; si no, queda registrado, retiene memoria y puede seguir llamando código de una pantalla que ya no existe.

**5. ¿En qué casos usarías una notificación local y en cuáles una push de Firebase?**
Local: cuando el evento nace en el propio celular (recordatorios, alarmas, cambios del dispositivo) y no requiere internet. Push de Firebase: cuando el evento viene de un servidor o de otro usuario (un aviso del docente, una nota nueva, un mensaje) y debe llegar aunque la app esté cerrada.