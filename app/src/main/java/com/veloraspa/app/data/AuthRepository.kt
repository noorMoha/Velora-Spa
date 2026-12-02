package com.veloraspa.app.data

class AuthRepository(
    private val userDao: UserDao
) {

    suspend fun isEmailRegistered(email: String): Boolean {
        return userDao.getUserByEmail(email) != null
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String = "",
        password: String,
        role: String = "customer"
    ): Result<UserEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("يرجى تعبئة جميع الحقول المطلوبة"))
        }

        if (userDao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("البريد الإلكتروني مسجل مسبقاً"))
        }

        val newUser = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = phone.trim(),
            password = password,
            role = role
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
            return Result.failure(IllegalArgumentException("يرجى إدخال البريد الإلكتروني وكلمة المرور"))
        }

        val user = userDao.login(cleanEmail, password)
        return if (user != null) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("بيانات الدخول غير صحيحة"))
        }
    }

    suspend fun loginStaffOrAdmin(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("يرجى إدخال البريد الإلكتروني وكلمة المرور"))
        }

        val user = userDao.getUserByEmail(cleanEmail)
        return if (user != null && user.password == password && user.role != "customer") {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("حساب الإدارة أو الموظفين غير صحيح"))
        }
    }
}