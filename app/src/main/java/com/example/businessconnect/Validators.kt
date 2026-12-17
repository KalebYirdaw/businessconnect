package com.example.businessconnect

import android.util.Patterns

/** Each function returns an error message, or null when the value is fine. */
object Validators {

    fun businessName(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Business / store name is required"
            v.length < 2 -> "Name is too short"
            !v.any { it.isLetter() } -> "Name must contain letters"
            else -> null
        }
    }

    fun required(value: String, label: String): String? =
        if (value.isBlank()) "$label is required" else null

    fun personName(value: String, label: String, required: Boolean): String? {
        val v = value.trim()
        if (v.isEmpty()) return if (required) "$label is required" else null
        return when {
            v.length < 2 -> "$label is too short"
            !v.all { it.isLetter() || it == ' ' || it == '-' || it == '\'' || it == '.' } ->
                "$label can only contain letters"
            else -> null
        }
    }

    fun phone(value: String, required: Boolean = false): String? {
        val v = value.trim()
        if (v.isEmpty()) return if (required) "Phone number is required" else null
        if (!v.all { it.isDigit() || it == ' ' || it == '+' || it == '-' || it == '(' || it == ')' }) {
            return "Phone can only contain digits, spaces and +"
        }
        val digits = v.count { it.isDigit() }
        return if (digits < 9 || digits > 15) "Enter a valid phone number (9 to 15 digits)" else null
    }

    fun email(value: String, required: Boolean = false): String? {
        val v = value.trim()
        if (v.isEmpty()) return if (required) "Email is required" else null
        return if (Patterns.EMAIL_ADDRESS.matcher(v).matches()) null else "Enter a valid email address"
    }

    fun registrationNumber(value: String): String? {
        val v = value.trim()
        if (v.isEmpty()) return null
        return when {
            v.length > 25 -> "Registration number is too long"
            !v.all { it.isLetterOrDigit() || it == '/' || it == '-' || it == '.' || it == ' ' } ->
                "Use letters, numbers, / and - only"
            else -> null
        }
    }

    fun username(value: String): String? {
        val v = value.trim()
        return when {
            v.length < 3 -> "Username must be at least 3 characters"
            !v.all { it.isLetterOrDigit() || it == '.' || it == '_' } ->
                "Username can only use letters, numbers, . and _"
            else -> null
        }
    }

    fun password(value: String): String? =
        if (value.length < 6) "Password must be at least 6 characters" else null
}
