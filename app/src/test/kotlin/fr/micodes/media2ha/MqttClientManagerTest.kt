package fr.micodes.media2ha

import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MqttClientManagerTest {

    @Test
    fun `retry backoff grows then caps at 60 seconds`() {
        assertEquals(5, MqttClientManager.retryDelaySeconds(0))
        assertEquals(10, MqttClientManager.retryDelaySeconds(1))
        assertEquals(20, MqttClientManager.retryDelaySeconds(2))
        assertEquals(40, MqttClientManager.retryDelaySeconds(3))
        assertEquals(60, MqttClientManager.retryDelaySeconds(4))
        assertEquals(60, MqttClientManager.retryDelaySeconds(10))
    }

    @Test
    fun `retry backoff tolerates a negative attempt`() {
        assertEquals(5, MqttClientManager.retryDelaySeconds(-3))
    }

    @Test
    fun `work is accepted only while the session is open`() {
        assertTrue(MqttClientManager.acceptsWork(closed = false, executorShutdown = false))
        assertFalse(MqttClientManager.acceptsWork(closed = true, executorShutdown = false))
        assertFalse(MqttClientManager.acceptsWork(closed = false, executorShutdown = true))
    }

    @Test
    fun `connect options carry the username and password`() {
        val options = MqttClientManager.connectOptions("user", "secret".toCharArray(), "will/topic")
        assertEquals("user", options.userName)
        assertArrayEquals("secret".toCharArray(), options.password)
    }

    @Test
    fun `connect options skip credentials when the username is blank`() {
        val options = MqttClientManager.connectOptions("", "secret".toCharArray(), "will/topic")
        assertNull(options.userName)
        assertNull(options.password)
    }

    @Test
    fun `connect options tolerate a username without a password`() {
        val options = MqttClientManager.connectOptions("user", null, "will/topic")
        assertEquals("user", options.userName)
        assertNull(options.password)
    }
}
