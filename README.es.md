# Better Iron Party

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

Better Iron Party identifica los objetos que deja un Ironman o Group Ironman. Puedes ver el dueño en el suelo, cambiar el orden de **Take** y consultar las recogidas confirmadas por el grupo.

![El nombre LoxorionIron aparece sobre el Anglerfish en el suelo y en la opción Take del menú.](docs/images/anglerfish.png)

**Ejemplo en el juego.** LoxorionIron dejó el Anglerfish en el suelo. Su nombre aparece sobre el pez y junto a **Take** en el menú del clic derecho. En la cuenta de otro iron con la protección activa, **Walk here** aparece encima de **Take**.

## Primeros pasos

Con el complemento activo elige **Language / Idioma → Español**. La primera línea cambia a **Idioma**. Pasa el cursor sobre la siguiente opción para leer la ayuda. La preferencia se guarda en el perfil.

### Preparar el grupo

1. Activa **Party** y **Better Iron Party** en cada cliente. Entra en el mismo mundo y en la misma RuneLite Party que tus compañeros. El grupo del juego por sí solo no comparte esos datos.
2. Abre el engranaje del plugin y elige **Language / Idioma → Español**. Cambian el panel y las indicaciones del propietario. Se conservan los nombres de jugadores, objetos y acciones del juego.
3. Pide a un iron que use **Drop** con una pala en una casilla vacía. Si se llama Alex, tanto él como sus compañeros verán `Spade - Ironman: Alex` en el suelo y `Take Spade [Ironman: Alex]` en el menú cuando el objeto esté visible. Esto también se aplica a la comida, las pociones de Xeric y los demás objetos registrados.
4. Haz clic en la firma del panel lateral para abrir el código en GitHub. En la configuración, coloca el cursor sobre la firma para consultar la dirección.

### Controlar la prioridad de Take

Desactiva **Cambiar prioridad de Take** para conservar el menú habitual y las etiquetas. El plugin guarda las preferencias individuales. Para proteger los objetos de otros irons, activa esa opción y **Proteger objetos del grupo**. En una cuenta Ironman o Group Ironman dentro de la RuneLite Party, **Take** y el nombre del objeto ajeno aparecen en gris debajo de **Walk here**. Tus propios objetos y las cuentas normales conservan los colores y la prioridad habituales. Fuera de la RuneLite Party, el complemento deja el menú intacto. Con **Omitir con Shift**, mantén Shift antes de abrir el menú para recuperar la prioridad normal temporalmente.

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

### Llegué después de que el iron dejara el objeto

Activa **Sincronizar objetos del suelo** en ambos clientes. Al entrar en la Party o cargar la sala, espera tres ticks para la solicitud de sincronización. El dueño responde con los objetos que todavía registra en el mismo mundo. Para repetir la consulta, desactiva y vuelve a activar la opción.

Cada cliente guarda en memoria el dueño, el mundo, la casilla (X, Y y planta), el ID del objeto y el identificador del registro durante la sesión. Con ambos clientes actualizados, la marca se mantiene sin límite de tiempo. El iron puede reenviar el registro desde otra sala. La etiqueta solo aparece cuando el juego muestra el objeto. Cuando se recoge o desaparece la última copia de ese iron, su cliente anuncia la retirada. Si ocurre fuera de su vista, se comprueba la casilla al volver. Cambiar de mundo o de Party, cerrar sesión o desactivar el complemento borra los registros.

### Leer el panel lateral

Pulsa el icono del frasco dorado. Si Ana recoge dos peces en acciones distintas, verás su nombre, el pescado con **×2** y dos horas del reloj local. Si también recoge una poción, el total pasa a tres recogidas y una jugadora. El panel conserva los últimos 60 eventos. **Borrar historial** limpia tu lista local y conserva las marcas del suelo y las listas de tus compañeros.

### Confirmar una recogida

Cuando el iron recupera su propio objeto, se omite la recogida. Para registrar una recogida de una cuenta normal, el cliente busca un único dueño y una única entrada de ese objeto en la casilla. Tras **Take**, comprueba el aumento en el inventario y la disminución o desaparición en el suelo con el jugador en esa casilla. El intento caduca a los 20 ticks. Una vez observado un cambio, el otro debe llegar como máximo en el tick siguiente. Objetos idénticos mezclados, otro clic o retrasos pueden impedir la confirmación.

Si falta la marca, comprueba el mundo, la party, la visibilidad y **Sincronizar objetos del suelo** en ambos clientes. Si ves el objeto pero falta el registro, revisa **Compartir recogidas** en quien lo recogió y **Historial de recogidas** en quien consulta. Los mensajes compartidos sobre objetos y recogidas sirven para coordinar al grupo.

## Prueba con dos cuentas

Utiliza un objeto barato en una casilla vacía. Espera a que el iron aparezca en la lista de la Party, elige **Drop** a mano y permanece en la misma posición durante tres ticks. En la cuenta normal, comprueba que Take conserve su color y posición. Con otro iron de la Party, comprueba que Take aparezca en gris debajo de Walk here. Mantén Shift y vuelve a abrir el menú para recuperar la prioridad habitual. El dueño puede recuperar otro objeto para verificar que el historial omite esa devolución. Al cambiar de sala, espera tres ticks para la solicitud de sincronización. Se conserva el identificador del registro. Recoger de una vez una pila de 50 flechas genera un registro.

## Resolver problemas

| Síntoma | Qué comprobar |
| --- | --- |
| La marca desaparece al cambiar de sala | Comprueba que el objeto siga visible y el dueño conectado. Desactiva y vuelve a activar la sincronización en ambos clientes para pedir una actualización. |
| El dueño aparece pero el menú no cambia | Revisa la prioridad de Take, la protección del grupo y Shift. Comprueba si otro complemento reordena el menú. |
| Aparecen varios dueños | Separa objetos idénticos en casillas distintas y repite la prueba de uno en uno. |
| El historial se vació al cambiar de mundo | La lista dura una sesión. Se limpia al cambiar de mundo o de Party, volver al inicio de sesión o desactivar el complemento. |

## Mensajes y privacidad

RuneLite Party identifica al remitente. El grupo recibe el mundo, las coordenadas, la planta, el ID del objeto, un identificador de sesión, el indicador de sincronización y los avisos de retirada. Al sincronizar, el cliente indica su mundo. La confirmación de recogida incluye el identificador del dueño en la Party y el del objeto registrado. El inventario se compara localmente. El historial se guarda en memoria y el complemento no envía capturas de pantalla. Puedes desactivar por separado el envío de objetos y recogidas.

## Compilar y comprobar

Con Gradle 8 y un JDK compatible con Java 11 ejecuta `gradle clean test jar`. El JAR se guarda en `build/libs/`. Si falta la opción de idioma, comprueba la versión y reinicia el cliente después de actualizar.

## Referencia de opciones

### Opciones iniciales

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Idioma | English | Idioma del panel y los mensajes. |
| Cambiar prioridad de Take | Sí | Desactiva esta opción para conservar la posición normal de Take en todas las cuentas, incluidas las iron. |
| Proteger objetos del grupo | Sí | En cuentas iron dentro de la Party, muestra Take en gris debajo de Walk here para objetos de otro iron. |
| Proteger otros objetos en iron | Sí | En una cuenta iron, también reduce la prioridad de objetos ajenos del suelo. |
| Omitir con Shift | Sí | Mantén Shift para recuperar la prioridad normal de Take. |
| Marcar casillas de objetos | Sí | Dibuja el borde de las casillas con objetos de un iron. |
| Etiquetas en el suelo | Sí | Muestra el objeto y el nombre del iron en el suelo, incluso en tus propios objetos. |
| Dueño en el menú | Sí | Añade el nombre del iron al menú del suelo. |
| Compartir recogidas | Sí | Envía tus recogidas confirmadas a la Party de RuneLite. |
| Historial de recogidas | Sí | Muestra en el panel las recogidas de los miembros de la Party. |
| Compartir objetos del iron | Sí | Avisa al grupo cuando el iron deja o retira un objeto registrado. |
| Sincronizar objetos del suelo | Sí | Solicita y reenvía objetos activos al entrar en el grupo o cargar una sala. |

## Apoya el proyecto

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Sitio oficial · Loxorion.com](https://www.loxorion.com)

Gracias por seguir el canal, suscribirte, regalar subs en Twitch y contribuir al proyecto. Cada café me ayuda a dedicar más tiempo a las pruebas y a mejorar estas guías.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/Better-Iron-Party)</sub>
