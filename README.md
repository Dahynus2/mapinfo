# Map Info (Fabric 1.21.8)

Mod para Minecraft **1.21.8** (Fabric) que, al pasar el cursor sobre un mapa en tu
inventario/cofre/hotbar, muestra:

- La **previsualización** del mapa dentro del tooltip.
- Debajo del mapa, la información:
  - **Creado por:** jugador que creó el mapa.
  - **Coordenadas aprox.:** X/Z de donde se creó (redondeadas a 50 bloques) y la dimensión.
  - **Duplicado por:** si el mapa es una copia (hecha en la mesa de cartografía), se muestra
    quién lo duplicó y **no** se muestran las coordenadas.
- Si el mapa está **colocado** (marco, pared), no aparece nada: los tooltips solo existen al
  pasar el cursor sobre un item.

## Instalación

Requiere **Fabric Loader** y **Fabric API**.

| Dónde | Para qué |
|---|---|
| **Servidor** (`mods/`) | Necesario: es quien registra creador, coordenadas y duplicados. |
| **Cliente** (`mods/`) | Necesario para ver la previsualización y la información. |

Los jugadores sin el mod pueden entrar al servidor igual (no se envían paquetes propios),
pero no verán el tooltip.

> Solo se registran los mapas **creados después** de instalar el mod. Los mapas antiguos o
> de botín/aldeanos muestran "Creado por: desconocido".

## Cómo funciona

- Al usar un mapa vacío, el servidor guarda en el item (componente `custom_data`) el nombre
  del jugador y su posición aproximada.
- Al copiar un mapa en la mesa de cartografía, la copia se marca y, cuando un jugador la saca,
  se guarda su nombre como duplicador.
- Limitación de vanilla: la mesa de cartografía entrega 2 mapas idénticos (original + copia)
  en una sola pila, así que **ambos** quedan marcados como duplicados (ocultan coordenadas).
  El creador original sigue apareciendo.
- Para cambiar el redondeo de coordenadas, edita `APPROX_STEP` en
  `src/main/java/com/mapinfo/MapInfo.java`.
- La previsualización solo se dibuja si el cliente tiene los datos del mapa (los mapas que
  llevas en tu inventario). Un mapa dentro de un cofre no tiene datos en tu cliente (limitación
  de Minecraft), pero la información de texto sí aparece.

## Compilar

Con Java 21:

```
./gradlew build
```

El `.jar` queda en `build/libs/mapinfo-1.0.0.jar` (no uses el `-sources.jar`).

## Subir a GitHub

1. Crea un repositorio nuevo y sube **todo** el contenido de esta carpeta
   (incluida la carpeta oculta `.github`).
2. En la pestaña **Actions** se compila solo; el `.jar` aparece como *artifact*.
3. Para publicar un release, crea un tag `v1.0.0`: el workflow adjunta el `.jar`.
