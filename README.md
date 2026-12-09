# Solo Leveling: El Sistema (Fabric 1.21.1)

Conviértete en el **Jugador**. Mod de Fabric para Minecraft 1.21.1 inspirado en Solo Leveling.

## Instalación
1. Instala **Fabric Loader** para 1.21.1 y el mod **Fabric API**.
2. Copia `solo-leveling-el-sistema-1.0.0.jar` en tu carpeta `.minecraft/mods`.
3. Entra en un mundo y espera al despertar del Sistema.

## Qué incluye
- **Despertar**: cinemática del Sistema la primera vez que entras.
- **Niveles 1–100** con XP por matar monstruos, completar mazmorras y la misión diaria.
- **Rangos** E → D → C → B → A → S → **Monarca de las Sombras** (nivel 100).
- **5 estadísticas** con 5 puntos por nivel: Fuerza (daño), Vitalidad (vida), Agilidad (velocidad y velocidad de ataque), Percepción (armadura, suerte y detección de enemigos al agacharte) e Inteligencia (maná y regeneración).
- **Ventana de Estado** [K] y HUD con nivel, rango, XP y maná.
- **7 habilidades** con maná y enfriamiento (teclas configurables en Controles):

| Tecla | Habilidad | Nivel |
|---|---|---|
| G | Carrera | 3 |
| H | Intención Asesina | 8 |
| J | Sigilo | 12 |
| R | ¡Levántate! (agachado: reunir ejército) | 20 |
| Y | Autoridad del Gobernante | 30 |
| B | Intercambio de Sombras | 45 |
| N | Dominio del Monarca | 65 |

- **Cambio de clase a Nigromante (nivel 20)**: los monstruos caídos dejan su alma unos segundos y puedes extraerla como **sombra** (3 intentos). Las sombras te siguen entre dimensiones, te defienden, atacan a quien atacas y no te pueden herir. Los jefes de mazmorra se convierten en **Comandantes** (más grandes, más fuertes y brillantes).
- **Misión diaria**: recorre 1000 bloques, derrota 20 monstruos y salta 100 veces antes del amanecer. Si fallas, la **Zona de Penalización** te espera.
- **Puertas**: cada ~12 min aparece una Puerta de rango E–S cerca de un jugador. Entra en ella para desatar 3 oleadas y un **jefe** con barra de jefe; si la conquistas, recibes XP, puntos y botín. Si la abandonas... **ruptura de mazmorra**.

## Comandos
- `/sistema` – estado en el chat.
- `/sistema admin xp <n>` · `puntos <n>` · `puerta` · `puertas activar|desactivar|intervalo <min>` · `reiniciar` (requiere permisos de operador).

## Novedades 1.1
- **Objetos**: piedras de maná y esencia, pociones, elixir, Piedra de Retorno, Llave de Mazmorra, Caja Aleatoria, Fragmento de Poder y 5 dagas con efectos.
- **Oro y Tienda del Sistema** [U]: compra objetos y vende piedras. **Mercader de la Asociación** ambulante.
- **Bestias mágicas**: variantes con nombre y tamaño propio en mazmorras y manadas nocturnas.
- **Misiones principales** (12 etapas con recompensas) y **misiones de emergencia**.
- Los jefes extraídos se convierten en comandantes con nombre propio.

## Novedades 1.2
- **Bestias con modelo 3D propio y animado**: Hormiga Mutante, Rey Hormiga (alado, invoca hormigas), Cerbero (tres cabezas, aliento de fuego), Coloso de Piedra (golpe sísmico) y Caballero Rojo Sangre (embestida). Huevos de spawn en la pestaña creativa.
- **Mapas de mazmorra**: cada Puerta te transporta a una arena construida en la dimensión de mazmorras, con 6 temáticas según el rango (Cripta de Piedra, Templo del Desierto, Caverna Helada, Abismo de Pizarra, Fortaleza Infernal, Torre del Demonio). Al vencer al jefe se abre un portal de salida que te devuelve a donde estabas.
- Nuevos jefes: Coloso de Piedra (D), Igris el Rojo Sangre (B), Cerbero (A), Rey Hormiga (S). Extráelos para conseguir a Igris o a Beru en tu ejército.

## Novedades 1.3
- **Estructuras** que aparecen mientras exploras: Puesto de la Asociación de Cazadores (con NPCs), Ruinas de Mazmorra (generador de monstruos y cofres), Torre de Vigilancia (centinelas y botín) y Santuario de la Estatua (pisa el altar para iniciar la Prueba del Santuario). `/sistema estructuras` lista las cercanas.
- **NPCs** (clic derecho): Presidente Kang Dae-Ho (contratos de caza), Mercader Park Min-Jae (comerciante), Cazadora Seo Ha-Rin (cadena de 7 misiones secundarias) y Maestro Herrero (repara y afila hasta Afilado X).
- **Contratos de caza** con seguimiento en el HUD y recompensas extra cada 5 contratos.

## Novedades 1.4
- **Kamish, el Dragón Calamidad**: jefe mundial con modelo 3D (alas, cuello y cola animados), barra de jefe, aliento de fuego, ráfaga de alas y rugido. Se invoca con el **Sello de Kamish** (Tienda, nivel 80). Suelta la Ira de Kamish, escamas, esencias y fragmentos.
- **Baran, Rey de los Demonios**: jefe alternativo de las Puertas de rango S; lanza rayos y te atrae con su látigo.
- **Lobo Colmillo de Acero**: nuevo monstruo en manadas y mazmorras D/C.
- **Armaduras**: conjunto del Caballero Rojo (Resistencia + Velocidad) y conjunto del **Monarca** (Fuerza II, visión nocturna, maná extra y potencia a tu ejército). Botín de Igris/Baran o Tienda.
- **Almacén de sombras**: guarda tu ejército dentro de tu sombra e invócalo donde quieras (Ventana de Estado).
- **Títulos** con bonificaciones: Lobo Asesino, Matademonios, El que Superó la Adversidad, Rey de los Muertos y Monarca de las Sombras.
- La Tienda ahora tiene páginas.

## Novedades 1.5 — La Saga del Monarca
Seis capítulos de la historia. Cada uno construye una gran estructura bloque a bloque cerca de ti, con su NPC y su jefe. El HUD muestra una flecha y la distancia hasta el objetivo (`/sistema saga`).
1. **La Doble Mazmorra** (nivel 5): Templo de Cartenon con cúpula, anillo de estatuas y el dios en su trono. NPC: Veterano Oh Sung-Taek.
2. **El Castillo del Demonio** (nivel 20): torre de 40 bloques con escalera en espiral, 4 pisos de demonios y Baran en la cima. NPC: Lirael.
3. **La Puerta Roja** (nivel 35): mundo helado con agujas de hielo, el gran arco rojo y Baruka con sus elfos. NPC: Sanadora Yoon Ji-Ah.
4. **La Isla de Jeju** (nivel 50): nido de hormigas gigante con cámara real y el Rey Hormiga. NPC: Maestro de Gremio Kwon.
5. **El Despertar de Kamish** (nivel 70): esqueleto de dragón de huesos sobre cenizas ardientes y su tesoro. NPC: Marcus Reid.
6. **La Guerra de los Monarcas** (nivel 90): Trono del Monarca con ejército petrificado y Antares, Rey de los Dragones (nuevo modelo). NPC: El Vigía del Sistema.
Recompensas: oro, puntos, Corazón del Rey Demonio (+10 INT), Esencia del Rey Dragón (+10 FUE/VIT), dagas legendarias y el conjunto del Monarca.

## Novedades 1.6
- Los NPCs son ahora personajes originales con cuerpo de jugador, skin propia, objeto en la mano y mirada que te sigue.
- Nuevo cuartel de la Asociación: edificio de dos alturas con tejado a dos aguas, entreplanta, lámparas colgantes, estandartes, fuente, farolas y bandera.
- Estructuras de la saga con mucho más detalle: escalinatas, columnas, frontones, braseros, lámparas de cadena, estandartes, contrafuertes, murallas con almenas, pisos amueblados, campamento helado, galerías del nido, armas de cazadores caídos y arcos en el Trono del Monarca.
