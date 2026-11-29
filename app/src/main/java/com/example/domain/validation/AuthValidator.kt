package com.example.domain.validation

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

enum class PasswordStrength(val label: String, val level: Int) {
    EMPTY("Enter password", 0),
    WEAK("Weak", 1),
    FAIR("Fair", 2),
    STRONG("Strong", 3),
    FORTRESS("Fortress", 4)
}

data class PasswordValidationResult(
    val isValid: Boolean,
    val errorMessage: String?,
    val strength: PasswordStrength,
    val hasMinLength: Boolean,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigit: Boolean,
    val hasSpecialChar: Boolean
)

object AuthValidator {
    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )
    private val NAME_REGEX = Regex("^[\\p{L}][\\p{L}\\s.'-]{1,59}$")
    private val PHONE_REGEX = Regex("^[+]?[0-9\\s()-]{7,20}$")
    private val URL_COUNT_REGEX = Regex("https?://", RegexOption.IGNORE_CASE)

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun validateFullName(fullName: String): ValidationResult {
        val trimmed = fullName.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(false, "Full name is required.")
            trimmed.length < 2 -> ValidationResult(false, "Full name must be at least 2 characters.")
            trimmed.length > 60 -> ValidationResult(false, "Full name must be 60 characters or fewer.")
            !NAME_REGEX.matches(trimmed) ->
                ValidationResult(false, "Enter a valid full name using letters, spaces, or hyphens.")
            else -> ValidationResult(true)
        }
    }

    fun validateEmail(email: String): ValidationResult {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(false, "Email address is required.")
            trimmed.length > 120 -> ValidationResult(false, "Email address is too long.")
            !EMAIL_REGEX.matches(trimmed) ->
                ValidationResult(false, "Enter a valid email address (e.g., name@domain.com).")
            else -> ValidationResult(true)
        }
    }

    fun validatePassword(password: String): PasswordValidationResult {
        val hasMinLength = password.length >= 8
        val hasUppercase = password.any { it.isUpperCase() }
        val hasLowercase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecialChar = password.any { !it.isLetterOrDigit() }

        val metRules = listOf(
            hasMinLength,
            hasUppercase,
            hasLowercase,
            hasDigit,
            hasSpecialChar
        ).count { it }

        val strength = when {
            password.isEmpty() -> PasswordStrength.EMPTY
            !hasMinLength || metRules <= 2 -> PasswordStrength.WEAK
            metRules == 3 -> PasswordStrength.FAIR
            metRules == 4 -> PasswordStrength.STRONG
            else -> PasswordStrength.FORTRESS
        }

        val errorMessage = when {
            password.isEmpty() -> "Password is required."
            !hasMinLength -> "Password must be at least 8 characters."
            !hasUppercase -> "Include at least 1 uppercase letter (A-Z)."
            !hasLowercase -> "Include at least 1 lowercase letter (a-z)."
            !hasDigit -> "Include at least 1 number (0-9)."
            !hasSpecialChar -> "Include at least 1 symbol (e.g., !@#\$%)."
            else -> null
        }

        return PasswordValidationResult(
            isValid = errorMessage == null,
            errorMessage = errorMessage,
            strength = strength,
            hasMinLength = hasMinLength,
            hasUppercase = hasUppercase,
            hasLowercase = hasLowercase,
            hasDigit = hasDigit,
            hasSpecialChar = hasSpecialChar
        )
    }

    fun validateLoginPassword(password: String): ValidationResult {
        return if (password.isEmpty()) {
            ValidationResult(false, "Password is required.")
        } else {
            ValidationResult(true)
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): ValidationResult {
        return when {
            confirmPassword.isEmpty() -> ValidationResult(false, "Please confirm your password.")
            password != confirmPassword -> ValidationResult(false, "Passwords do not match.")
            else -> ValidationResult(true)
        }
    }

    fun validateOptionalPhone(phone: String): ValidationResult {
        val trimmed = phone.trim()
        return if (trimmed.isEmpty() || PHONE_REGEX.matches(trimmed)) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Enter a valid phone number (7-20 digits).")
        }
    }

    fun validateSupportSubject(subject: String): ValidationResult {
        val trimmed = subject.trim()
        return when {
            trimmed.length < 4 -> ValidationResult(false, "Subject must be at least 4 characters.")
            trimmed.length > 100 -> ValidationResult(false, "Subject must be 100 characters or fewer.")
            else -> ValidationResult(true)
        }
    }

    fun validateSupportMessageWithSpamCheck(
        message: String,
        honeypotField: String,
        recentSubmissionMillis: Long?,
        nowMillis: Long
    ): ValidationResult {
        if (honeypotField.isNotBlank()) {
            return ValidationResult(false, "Automated submission rejected by spam protection.")
        }
        val trimmed = message.trim()
        if (trimmed.length < 12) {
            return ValidationResult(false, "Please enter a message of at least 12 characters.")
        }
        if (trimmed.length > 1200) {
            return ValidationResult(false, "Message must be 1200 characters or fewer.")
        }
        if (URL_COUNT_REGEX.findAll(trimmed).count() > 2) {
            return ValidationResult(false, "Too many URLs detected. Please limit external links.")
        }
        if (recentSubmissionMillis != null && nowMillis - recentSubmissionMillis < 15_000L) {
            return ValidationResult(false, "Please wait 15 seconds between support submissions.")
        }
        return ValidationResult(true)
    }
}
