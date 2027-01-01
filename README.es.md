# Better Iron Party

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

Better Iron Party identifica los objetos que deja un Ironman o Group Ironman. Puedes ver el dueño en el suelo, cambiar el orden de **Take** y consultar las recogidas confirmadas por el grupo.

![El nombre LoxorionIron aparece sobre el Anglerfish en el suelo y en la opción Take del menú.](docs/images/anglerfish.png)

**Ejemplo en el juego.** LoxorionIron dejó el Anglerfish en el suelo. Su nombre aparece sobre el pez y junto a **Take** en el menú del clic derecho. En la cuenta de un compañero con la protección activa, **Walk here** aparece encima de **Take**.

## Primeros pasos

Con el complemento activo elige **Language / Idioma → Español**. La primera línea cambia a **Idioma**. Pasa el cursor sobre la siguiente opción para leer la ayuda. La preferencia se guarda en el perfil.

### Preparar el grupo

1. Activa **Party** y **Better Iron Party** en cada cliente. Entra en el mismo mundo y en la misma RuneLite Party que tus compañeros. El grupo del juego por sí solo no comparte esos datos.
2. Abre el engranaje del plugin y elige **Language / Idioma → Español**. Cambian el panel y las indicaciones del propietario. Se conservan los nombres de jugadores, objetos y acciones del juego.
3. Pide a un iron que use **Drop** con una pala en una casilla vacía. Si se llama Alex, tanto él como sus compañeros verán `Spade - Ironman: Alex` en el suelo y `Take Spade [Ironman: Alex]` en el menú cuando el objeto esté visible. Esto también se aplica a la comida, las pociones de Xeric y los demás objetos registrados.
4. Haz clic en la firma del panel lateral para abrir el código en GitHub. En la configuración, coloca el cursor sobre la firma para consultar la dirección.

### Controlar la prioridad de Take

En la RuneLite Party, activa **Cambiar prioridad de Take** y **Proteger objetos del grupo**. Activa **Dueño en el menú** para ver el nombre junto a **Take**. Fuera de la Party, el complemento conserva el menú habitual.

| Opción | Efecto |
| --- | --- |
| Proteger otros objetos en iron | En cuentas iron, también baja la prioridad de objetos ajenos sin registro compartido. Desactívala para proteger solo los objetos registrados. |
| Marcar casillas de objetos | Dibuja el contorno de la casilla. |
| Etiquetas en el suelo | Muestra el objeto y el nombre de quien lo dejó, incluso al propio iron. |
| Dueño en el menú | Añade el propietario al objetivo de Take en el menú. |
| Compartir objetos del iron | Comunica al grupo los objetos registrados que deja el iron y sus retiradas. |
| Sincronizar objetos del suelo | Solicita y reenvía objetos activos al entrar en el grupo o cargar una sala. Actívala en ambos clientes si llegan en momentos distintos. |
| Compartir recogidas | Envía al grupo las recogidas confirmadas de la cuenta normal. |
| Historial de recogidas | Muestra el historial lateral. Borrar historial limpia la lista local. |

## Cambios en la versión 1.1.1

### ¿Por qué un compañero recogió la poción en Vespula?

Un iron murió en Vespula y un compañero de cuenta normal recogió una de las pociones por accidente. **Take** seguía apareciendo primero. La versión 1.1.0 esperaba un clic en **Drop** para identificar al dueño. Al morir, las pociones caían automáticamente. Además, aunque la Party conociera al dueño, el complemento solo bajaba la prioridad de **Take** en las cuentas iron.

Ahora, en Chambers of Xeric (CoX), el cliente del iron compara las pociones y la comida cocinada de la raid que perdió del inventario con los objetos que aparecieron en la casilla de la muerte en un plazo de seis ticks. Si falta la actualización del inventario o del suelo, el objeto puede quedar sin marcar.

### Qué ve cada jugador

Comprueba la versión **1.1.1** en el Plugin Hub de cada jugador. Todos deben estar en la misma RuneLite Party y en el mismo mundo. El iron activa **Compartir objetos del iron**. Sus compañeros activan **Cambiar prioridad de Take** y **Proteger objetos del grupo**. La protección comienza cuando llega el aviso.

| ¿Quién mira la poción de Alex? | Qué ve en el menú |
| --- | --- |
| Alex, el único dueño identificado | `Take Xeric's aid (4) [Ironman: Alex]` aparece en verde encima de **Walk here** y las demás recogidas. Alex puede recogerla con el clic izquierdo. |
| Ben, otro iron o Group Ironman | **Take** aparece en gris debajo de **Walk here**. Si el complemento confirma que Alex perdió la poción al morir en CoX, cancela el clic de Ben incluso con Shift o con la prioridad desactivada. |
| Sam, cuenta normal (main) | **Walk here** aparece antes de **Take** en gris. Para recogerla a propósito, Sam puede elegir **Take** con el botón derecho o mantener Shift y hacer clic con **Omitir con Shift** activado. |

Si Ben también muere, ve sus objetos en verde y los de Alex en gris. Alex ve lo contrario. Las dosis o casillas distintas muestran el nombre de cada dueño. Dos pociones idénticas en la misma casilla muestran `[Ironman: Alex] [Ironman: Ben]`. El juego no permite elegir una copia concreta, así que el complemento puede bloquear a ambos irons mientras sigan activos los dos registros.

El bloqueo del clic solo se aplica a pociones identificadas al morir en CoX. La comida y los objetos que se dejan a mano siguen las reglas de prioridad del menú. Cada cliente aplica la protección al recibir el aviso. Los jugadores fuera de la Party o sin la actualización pueden recoger lo que permita el juego.

### ¿Qué pasa si el iron está corriendo?

El nombre podía faltar si el iron se movía entre el clic en **Drop** y la aparición del objeto. El complemento ahora comprueba las casillas recorridas durante los tres ticks de detección y distingue objetos iguales de distintas posiciones del inventario. Los seis ticks tras la muerte sirven para identificar el objeto. Una vez confirmado, el registro permanece en la casilla original sin límite de tiempo durante la sesión.

### Llegué después de que el iron dejara el objeto

Activa **Sincronizar objetos del suelo** en ambos clientes. Al entrar en la Party o cargar la sala, espera tres ticks para la solicitud de sincronización. El dueño responde con los objetos que todavía registra en el mismo mundo. Para repetir la consulta, desactiva y vuelve a activar la opción.

Cada cliente guarda en memoria el dueño, el mundo, la casilla (X, Y y planta), el ID del objeto y el identificador del registro durante la sesión. Con ambos clientes actualizados, la marca se mantiene sin límite de tiempo. El iron puede reenviar el registro desde otra sala. La etiqueta solo aparece cuando el juego muestra el objeto. Cuando se recoge o desaparece la última copia de ese iron, su cliente anuncia la retirada. Si ocurre fuera de su vista, se comprueba la casilla al volver. Cambiar de mundo o de Party, cerrar sesión o desactivar el complemento borra los registros.

### Leer el panel lateral

Pulsa el icono del frasco dorado. Si Ana recoge dos peces en acciones distintas, verás su nombre, el pescado con **×2** y dos horas del reloj local. Si también recoge una poción, el total pasa a tres recogidas y una jugadora. El panel conserva los últimos 60 eventos. **Borrar historial** limpia tu lista local y conserva las marcas del suelo y las listas de tus compañeros.

### Confirmar una recogida

Cuando el iron recupera su propio objeto, se omite la recogida. Para registrar una recogida de una cuenta normal, el cliente busca un único dueño y una única entrada de ese objeto en la casilla. Tras **Take**, comprueba el aumento en el inventario y la disminución o desaparición en el suelo con el jugador en esa casilla. El intento caduca a los 20 ticks. Una vez observado un cambio, el otro debe llegar como máximo en el tick siguiente. Objetos idénticos mezclados, otro clic o retrasos pueden impedir la confirmación.

Si falta la marca, comprueba el mundo, la party, la visibilidad y **Sincronizar objetos del suelo** en ambos clientes. Si ves el objeto pero falta el registro, revisa **Compartir recogidas** en quien lo recogió y **Historial de recogidas** en quien consulta. Los mensajes compartidos sobre objetos y recogidas sirven para coordinar al grupo.

## Prueba con dos cuentas

Utiliza un objeto barato en una casilla vacía. Espera a que el iron aparezca en la lista de la Party, elige **Drop** a mano y permanece en la misma posición durante tres ticks. En la cuenta normal y en otro iron de la Party, comprueba que Take aparezca en gris debajo de Walk here. Mantén Shift y vuelve a abrir el menú para recuperar la prioridad habitual. El dueño puede recuperar otro objeto para verificar que el historial omite esa devolución. Al cambiar de sala, espera tres ticks para la solicitud de sincronización. Se conserva el identificador del registro. Recoger de una vez una pila de 50 flechas genera un registro.

## Resolver problemas

| Síntoma | Qué comprobar |
| --- | --- |
| La marca desaparece al cambiar de sala | Comprueba que el objeto siga visible y el dueño conectado. Desactiva y vuelve a activar la sincronización en ambos clientes para pedir una actualización. |
| El dueño aparece pero el menú no cambia | Revisa la prioridad de Take, la protección del grupo y Shift. Comprueba si otro complemento reordena el menú. |
| Aparecen varios dueños | Separa objetos idénticos en casillas distintas y repite la prueba de uno en uno. |
| El historial se vació al cambiar de mundo | La lista dura una sesión. Se limpia al cambiar de mundo o de Party, volver al inicio de sesión o desactivar el complemento. |

## Mensajes y privacidad

RuneLite Party identifica al remitente. El grupo recibe el mundo, las coordenadas, la planta, el ID del objeto, un identificador del objeto soltado, una señal para las pociones perdidas al morir en CoX, el indicador de sincronización y los avisos de retirada. Al sincronizar, el cliente indica su mundo. La confirmación de recogida incluye el identificador del dueño en la Party y el del objeto registrado. El inventario se compara localmente. El historial se guarda en memoria y el complemento no envía capturas de pantalla. Puedes desactivar por separado el envío de objetos y recogidas.

## Compilar y comprobar

Con Gradle 8 y un JDK compatible con Java 11 ejecuta `gradle clean test jar`. El JAR se guarda en `build/libs/`. Si falta la opción de idioma, comprueba la versión y reinicia el cliente después de actualizar.

## Referencia de opciones

### Opciones iniciales

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Idioma | English | Idioma del panel y los mensajes. |
| Cambiar prioridad de Take | Sí | Desactívala para conservar el orden habitual de objetos normales. La reserva de pociones de muerte en CoX sigue activa entre irons. |
| Proteger objetos del grupo | Sí | Da prioridad a tus objetos de iron en verde y muestra los de otro iron en gris debajo de Walk here, también en cuentas normales. |
| Proteger otros objetos en iron | Sí | En una cuenta iron, también reduce la prioridad de objetos ajenos del suelo. |
| Omitir con Shift | Sí | Mantén Shift para recuperar la prioridad normal. Los demás irons siguen sin poder recoger una poción reservada tras una muerte en CoX. |
| Marcar casillas de objetos | Sí | Dibuja el borde de las casillas con objetos de un iron. |
| Etiquetas en el suelo | Sí | Muestra el objeto y el nombre del iron en el suelo, incluso en tus propios objetos. |
| Dueño en el menú | Sí | Añade el nombre del iron al menú del suelo. |
| Compartir recogidas | Sí | Envía tus recogidas confirmadas a la Party de RuneLite. |
| Historial de recogidas | Sí | Muestra en el panel las recogidas de los miembros de la Party. |
| Compartir objetos del iron | Sí | Avisa al grupo de objetos dejados a mano, suministros identificados al morir en CoX y retiradas. |
| Sincronizar objetos del suelo | Sí | Solicita y reenvía objetos activos al entrar en el grupo o cargar una sala. |

## Apoya el proyecto

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Sitio oficial · Loxorion.com](https://www.loxorion.com)

Gracias por seguir el canal, suscribirte, regalar subs en Twitch y contribuir al proyecto. Cada café me ayuda a dedicar más tiempo a las pruebas y a mejorar estas guías.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/Better-Iron-Party)</sub>
