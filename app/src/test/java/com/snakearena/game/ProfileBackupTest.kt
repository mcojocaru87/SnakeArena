package com.snakearena.game

import org.junit.Assert.*
import org.junit.Test

class ProfileBackupTest {
    @Test fun roundTripPreservesAllProfilesAndSettings() {
        val profiles=listOf(mapOf("name" to "One","record" to 321,"music" to true),mapOf("name" to "Two","xp" to 400,"rightBoost" to true),mapOf("name" to "Three","battery" to true))
        val decoded=ProfileBackup.decode(ProfileBackup.encode(profiles,1))
        assertEquals(1,decoded.active)
        assertEquals(profiles,decoded.profiles)
    }
    @Test fun unknownKeysAreNotExported() {
        val decoded=ProfileBackup.decode(ProfileBackup.encode(listOf(mapOf("name" to "One","unknown" to "secret"),emptyMap(),emptyMap()),0))
        assertFalse(decoded.profiles[0].containsKey("unknown"))
    }
    @Test(expected=IllegalArgumentException::class) fun invalidFormatRejected() {
        ProfileBackup.decode("""{"format":"Wrong","version":1,"active":0,"profiles":[{},{},{}]}""")
    }
    @Test(expected=IllegalStateException::class) fun invalidSettingRejected() {
        ProfileBackup.decode("""{"format":"SnakeArena","version":1,"active":0,"profiles":[{"skin":99},{},{}]}""")
    }
}
