package com.veloraspa.app.data

class AuthRepository(
    private val userDao: UserDao
) {

    suspend fun isEmailRegistered(email: String): Boolean {
        val cleanEmail = email.trim()
        return userDao.getUserByEmail(cleanEmail) != null ||
                userDao.getUserByEmail(cleanEmail.lowercase()) != null
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String = "",
        password: String,
        role: String = "customer"
    ): Result<UserEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please fill in all required fields."))
        }

        if (userDao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("This email is already registered."))
        }

        val newUser = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = phone.trim(),
            password = password,
            role = role.trim().lowercase()
        )

        return try {
            val insertedId = userDao.insertUser(newUser).toInt()
            Result.success(newUser.copy(id = insertedId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your email and password."))
        }

        val user = userDao.login(cleanEmail, password)
            ?: userDao.login(cleanEmail.lowercase(), password)

        return if (user != null) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Invalid email or password."))
        }
    }

    suspend fun loginStaffOrAdmin(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your email and password."))
        }

        val user = userDao.getUserByEmail(cleanEmail)
            ?: userDao.getUserByEmail(cleanEmail.lowercase())

        return if (user != null && user.password == password && !user.role.equals("customer", ignoreCase = true)) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Invalid staff or admin credentials."))
        }
    }
}