package net.torosamy.torosamyBind.utils

import net.torosamy.torosamyBind.TorosamyBind
import net.torosamy.torosamyBind.listener.BindListener


object ListenerUtil {
    fun registerListener() {
        TorosamyBind.getInstance().server.pluginManager.registerEvents(BindListener(),TorosamyBind.getInstance())
    }

}