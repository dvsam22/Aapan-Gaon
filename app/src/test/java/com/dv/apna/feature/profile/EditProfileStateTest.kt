package com.dv.apna.feature.profile

import com.dv.apna.feature.profile.presentation.state.EditProfileState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditProfileStateTest {

    @Test
    fun `canSaveChanges is false until fields change and firstName is non-blank`() {
        val unchanged = EditProfileState(
            firstName = "Ramesh",
            lastName = "Verma",
            initialFirstName = "Ramesh",
            initialLastName = "Verma"
        )
        assertFalse(unchanged.hasChanges)
        assertFalse(unchanged.canSaveChanges)

        val changed = unchanged.copy(gender = "Male")
        assertTrue(changed.hasChanges)
        assertTrue(changed.canSaveChanges)

        val emptyFirstName = changed.copy(firstName = "   ")
        assertFalse(emptyFirstName.canSaveChanges)
    }

    @Test
    fun `fullName joins trimmed first and last names`() {
        val state = EditProfileState(firstName = "  Ramesh ", lastName = " Verma ")
        assertEquals("Ramesh Verma", state.fullName)
    }
}
