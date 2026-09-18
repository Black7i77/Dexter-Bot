package com.black7i77.dexterbot

import com.black7i77.dexterbot.engine.BotParser
import com.black7i77.dexterbot.model.ActionType
import com.black7i77.dexterbot.model.TriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class BotParserTest {
    @Test fun parsesBatteryReminder() {
        val p = BotParser.parse("When my battery drops below 20%, remind me to charge the phone")
        assertNotNull(p)
        assertEquals(TriggerType.BATTERY_BELOW, p!!.trigger.type)
        assertEquals(20, p.trigger.threshold)
        assertEquals(ActionType.NOTIFY, p.actions.first().type)
    }

    @Test fun parsesChargingVolume() {
        val p = BotParser.parse("When I am charging set media volume to 40% and vibrate")!!
        assertEquals(TriggerType.POWER_CONNECTED, p.trigger.type)
        assertEquals(2, p.actions.size)
    }

    @Test fun parsesDailyTime() {
        val p = BotParser.parse("Every day at 11 pm remind me to charge the phone")!!
        assertEquals(TriggerType.DAILY_TIME, p.trigger.type)
        assertEquals(23, p.trigger.hour)
    }
}
