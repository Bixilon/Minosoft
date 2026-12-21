/*
 * Minosoft
 * Copyright (C) 2020-2026 Moritz Zwerger
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * This software is not affiliated with Mojang AB, the original developer of Minecraft.
 */

package de.bixilon.minosoft.data.entities.entities.player.properties

import com.fasterxml.jackson.annotation.JsonInclude
import de.bixilon.kutil.json.JsonUtil.toJsonList
import de.bixilon.kutil.string.StringUtil.formatPlaceholder
import de.bixilon.kutil.url.URLUtil.toURL
import de.bixilon.kutil.uuid.UUIDUtil.trim
import de.bixilon.minosoft.assets.util.InputStreamUtil.readJsonObject
import de.bixilon.minosoft.data.entities.entities.player.properties.textures.PlayerTextures
import de.bixilon.minosoft.util.UrlUtil.openStream1
import java.util.*

data class PlayerProperties(
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    val textures: PlayerTextures? = null,
) {
    companion object {
        const val URL = "https://sessionserver.mojang.com/session/minecraft/profile/\${uuid}?unsigned=false"
        const val TEXTURE_PROPERTIES = "textures"


        fun fetch(uuid: UUID): PlayerProperties {
            val url = URL.formatPlaceholder("uuid" to uuid.trim())
            val data = url.toURL().openStream1().readJsonObject()

            var textures: PlayerTextures? = null

            data["properties"]?.toJsonList()?.let {
                for (property in it) {
                    check(property is Map<*, *>)
                    when (property["name"]) {
                        TEXTURE_PROPERTIES -> textures = PlayerTextures.of(property["value"].toString(), property["signature"]?.toString() ?: throw IllegalArgumentException("Texture data must be signed"))
                    }
                }
            }

            return PlayerProperties(
                textures = textures,
            )
        }
    }
}
