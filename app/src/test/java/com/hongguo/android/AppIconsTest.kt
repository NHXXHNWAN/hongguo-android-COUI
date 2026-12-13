package com.hongguo.android

import androidx.compose.ui.graphics.vector.ImageVector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIconsTest {
    @Test fun allRoundedAppIconsBuildCleanlyWithUnifiedViewport() {
        val getters = AppIcons::class.java.declaredMethods
            .filter { it.parameterCount == 0 && it.returnType == ImageVector::class.java }
        // COUI 第二十二轮：其余图标都换成了 COUIIcons，手机端只剩 COUI 没有对应的三枚（第二十三轮加下一集），外加 TV 侧栏保留的五枚。
        assertEquals(setOf("getPictureInPicture", "getWifi", "getSkipNext", "getHome", "getExplore", "getSearch", "getBookmarks", "getPerson"), getters.map { it.name }.filter { it.startsWith("get") }.toSet())
        for (getter in getters) {
            getter.isAccessible = true
            val vector = getter.invoke(AppIcons) as ImageVector
            assertEquals("${getter.name} viewportWidth", 24f, vector.viewportWidth, 0.001f)
            assertEquals("${getter.name} viewportHeight", 24f, vector.viewportHeight, 0.001f)
            assertTrue("${getter.name} must contain vector paths", vector.root.size > 0)
        }
    }
}
