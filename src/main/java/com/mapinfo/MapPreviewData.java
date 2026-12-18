package com.mapinfo;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

/**
 * Datos de un mapa para mostrar en el tooltip. Vive en el código común
 * (cliente y servidor) y solo contiene datos simples.
 *
 * @param mapId      id del mapa (puede ser null)
 * @param creator    nombre de quien creó el mapa (null = desconocido)
 * @param dimension  dimensión donde se creó (null = desconocida)
 * @param x          X aproximada de creación (null = no mostrar)
 * @param z          Z aproximada de creación (null = no mostrar)
 * @param duplicator nombre de quien lo duplicó (null = nadie / pendiente)
 * @param duplicate  true si el mapa es un duplicado
 */
public record MapPreviewData(
        Integer mapId,
        String creator,
        String dimension,
        Integer x,
        Integer z,
        String duplicator,
        boolean duplicate
) implements TooltipComponent {
}
