package com.jeancarlo.dualcoords.client.compat;

import com.jeancarlo.dualcoords.client.screen.CoordsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Solo se carga si Mod Menu está instalado. El botón ⚙ abre la lista de coordenadas. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CoordsScreen::new;
    }
}
