Guarda este archivo en `./.spec/specs/02-emerald-bank-economy.md`:

```markdown
# SPEC-02: Módulo de Economía y Banco Virtual de Esmeraldas

## 1. Objetivo
Implementar el sistema integral de economía virtual basado en esmeraldas. Debe gestionar el saldo de los jugadores por UUID, permitir depósitos/retiros físicos mediante comandos, sincronizar el balance en tiempo real con el cliente y renderizar el contador en el HUD y en las interfaces gráficas principales con formato numérico compacto.

## 2. Archivos Afectados

### Servidor y Capa Común:
- `src/main/java/com/rpg/economy/EmeraldBankManager.java` (Gestor de almacenamiento y lógica de inventario)
- `src/main/java/com/rpg/netcode/Payloads.java` (Adición del record `SyncBalancePayload`)
- `src/main/java/com/rpg/command/BankCommand.java` (Comando `/bank` con Brigadier)
- `src/main/java/com/rpg/RpgPerfection.java` (Inicialización del gestor y registro del comando)

### Cliente y Renderizado:
- `src/client/java/com/rpg/client/economy/ClientBankData.java` (Almacén del balance en memoria del cliente)
- `src/client/java/com/rpg/client/netcode/ClientDialogueNetcode.java` (Receptor de sincronización S2C)
- `src/client/java/com/rpg/client/ui/hud/EmeraldBankHudOverlay.java` (Renderizado sobre la barra de comida)
- `src/client/java/com/rpg/client/RpgPerfectionClient.java` (Registro del HUD overlay y mixin de pantallas)
- `src/client/java/com/rpg/client/mixin/AbstractContainerScreenMixin.java` (Inyección visual en contenedores/inventario/aldeanos)

> [!NOTE]
> Si encuentras una mejor forma de realizar la tarea u de organizar los archivos o ves conveniente a pro del funcionamiento y optimizacion de esta feature, puedes cambiar la organizacion de archivos, la construccion y el rol de estos, siempre a prior de conseguir la misma funcionalidad.

---

## 3. Especificación Funcional

### A. Gestión de Saldo y Persistencia (`EmeraldBankManager`)
- **Directorio de Datos:** `config/rpg_bank_data/<UUID>.json`.
- **Estructura JSON:**
  ```json
  {
    "uuid": "player-uuid",
    "balance": 15420,
    "updated_at": 1730000000000
  }

```

* **Ciclo de Vida:**
* `loadPlayer(UUID)` se invoca cuando el jugador entra al mundo (`ServerPlayConnectionEvents.JOIN`).
* `savePlayer(UUID)` y `unloadPlayer(UUID)` se invocan al desconectarse (`ServerPlayConnectionEvents.DISCONNECT`) para evitar fugas de memoria.
* Sincronización atómica mediante bloqueo `synchronized` para prevenir duplicaciones.

### B. Comandos de Depósito y Retiro (`/bank`)

* `/bank`: Muestra el saldo actual formateado con separadores de miles.
* `/bank balance`: Consulta directa y reenvío de payload de sincronización.
* `/bank deposit [cantidad]`:
* Si `cantidad` se omite o es `0`, deposita todas las esmeraldas y bloques de esmeralda del inventario (1 bloque = 9 esmeraldas).
* Consume los ítems físicos, añade el valor al saldo virtual y reproduce el sonido `SoundEvents.AMETHYST_BLOCK_CHIME`.


* `/bank withdraw <cantidad>`:
* Valida saldo suficiente.
* Genera primero bloques de esmeralda (para optimizar espacio en inventario) y el remanente en esmeraldas sueltas.
* Deduce el balance virtual y reproduce `SoundEvents.EXPERIENCE_ORB_PICKUP`.


* `/bank pay <jugador> <cantidad>`:
* Transfiere esmeraldas virtuales de forma segura entre jugadores online sin necesidad de ítems físicos.

### C. Formato Numérico Compacto

Para evitar saturación visual en la interfaz, el saldo se procesará con un conversor numérico:

* De `0` a `9,999`: Muestra el número exacto con comas (ej. `4,534`, `9,999`).
* De `10,000` a `999,999`: Formato con `k` y un decimal (ej. `10k`, `14.5k`, `850k`).
* De `1,000,000` en adelante: Formato con `M` (ej. `1.2M`, `50M`).

### D. Renderizado en el HUD (Encima de la barra de comida)

* **Ubicación:** Alineado a la derecha de la barra de muslitos de hambre (coordenada X base = `screenWidth / 2 + 91`, coordenada Y = `screenHeight - 49`).
* **Icono:** Ítem nativo `Items.EMERALD` dibujado en `16x16` (o su sprite renderizado en atlas de ítems) sustituyendo al rubí del mod original.
* **Texto:** Saldo compacto dibujado a la izquierda del icono con fuente Vanilla en color blanco (`0xFFFFFF`).
* **Comportamiento en Agua/Montura:** Si el jugador tiene barra de aire o barra de vida de montura activa, el indicador sube 10 píxeles para no solaparse.

### E. Renderizado en GUIs (Inventario y Aldeanos)

* Al abrir `InventoryScreen`, `MerchantScreen` (aldeanos) o `ChestScreen`:
* Se renderiza una pequeña caja rectangular de fondo oscuro (`0xCC101520` con contorno `0xFF2E3D52`) en la esquina superior derecha o adyacente al panel principal.
* En el interior de la caja se muestra el icono de la esmeralda y el saldo compacto del jugador.

---

## 4. Restricciones Técnicas

1. **Two-Phase Rendering Obligatorio:**
* La inyección en HUD y pantallas debe usar `GuiGraphicsExtractor` en Minecraft 26.x.
* En el HUD, engancharse a través de `HudRenderCallback` de Fabric API consumiendo el extractor oficial.


2. **Desacoplamiento de Red:**
* Crear el paquete inmutable:
```java
public record SyncBalancePayload(long balance) implements CustomPacketPayload { ... }

```


* Identificador: `rpg-perfection:sync_balance`.
* El cliente únicamente lee el valor recibido y actualiza `ClientBankData.setBalance(payload.balance())`.


3. **Manejo de Permisos:**
* `/bank` está disponible para cualquier jugador (`permissionLevel = 0`), no requiere permisos de Game Master.



---

## 5. Criterios de Aceptación

* [ ] Al escribir `/bank deposit` con esmeraldas o bloques de esmeralda en el inventario, estos se consumen y el saldo virtual aumenta.
* [ ] Al escribir `/bank withdraw 64`, se descuentan 64 esmeraldas del banco y se agregan 7 bloques y 1 esmeralda al inventario.
* [ ] El HUD muestra el icono de esmeralda con el texto formateado arriba de la comida sin temblores ni desalineación.
* [ ] Cifras de 10,000 o superiores se abrevian correctamente (ej. `10k`, `1.5M`).
* [ ] En la pantalla de aldeanos (`MerchantScreen`) y en el inventario (`InventoryScreen`), el balance se dibuja dentro de su marco rectangular correspondiente.
* [ ] Ejecutar `.\gradlew compileJava compileClientJava` finaliza con cero errores y cero advertencias.