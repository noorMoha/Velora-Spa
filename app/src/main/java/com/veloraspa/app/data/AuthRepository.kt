package com.veloraspa.app.data

class AuthRepository(
    private val userDao: UserDao
) {

    private suspend fun ensureDefaultCustomerSeeded() {
        val defaultEmail = "customer@veloraspa.com"
        if (userDao.getUserByEmail(defaultEmail) == null) {
            userDao.insertUser(
                UserEntity(
                    fullName = "Customer",
                    email = defaultEmail,
                    phone = "",
                    password = "customer123",
                    role = "customer"
                )
            )
        }
    }

    private suspend fun ensureDefaultAdminSeeded() {
        val adminEmail = "admin@veloraspa.com"
        if (userDao.getUserByEmail(adminEmail) == null) {
            userDao.insertUser(
                UserEntity(
                    fullName = "Admin",
                    email = adminEmail,
                    phone = "",
                    password = "admin123",
                    role = "admin"
                )
            )
        }
    }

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

        if (cleanEmail.equals("customer@veloraspa.com", ignoreCase = true)) {
            ensureDefaultCustomerSeeded()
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

        if (cleanEmail.equals("admin@veloraspa.com", ignoreCase = true)) {
            ensureDefaultAdminSeeded()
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