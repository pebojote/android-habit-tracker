package com.example.habittracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "HabitDatabase"
        private const val TABLE_HABITS = "habits"
        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_IS_COMPLETED = "is_completed"
        private const val KEY_STREAK = "streak"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE " + TABLE_HABITS + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_NAME + " TEXT,"
                + KEY_IS_COMPLETED + " INTEGER," + KEY_STREAK + " INTEGER" + ")")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_HABITS")
        onCreate(db)
    }

    fun addHabit(habit: Habit): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(KEY_NAME, habit.name)
        contentValues.put(KEY_IS_COMPLETED, if (habit.isCompleted) 1 else 0)
        contentValues.put(KEY_STREAK, habit.streak)
        val success = db.insert(TABLE_HABITS, null, contentValues)
        db.close()
        return success
    }

    fun getAllHabits(): List<Habit> {
        val habitList = ArrayList<Habit>()
        val selectQuery = "SELECT * FROM $TABLE_HABITS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)
        if (cursor.moveToFirst()) {
            do {
                val habit = Habit(
                    cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_IS_COMPLETED)) == 1,
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_STREAK))
                )
                habitList.add(habit)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return habitList
    }

    fun updateHabit(habit: Habit): Int {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(KEY_NAME, habit.name)
        contentValues.put(KEY_IS_COMPLETED, if (habit.isCompleted) 1 else 0)
        contentValues.put(KEY_STREAK, habit.streak)
        val success = db.update(TABLE_HABITS, contentValues, "$KEY_ID=?", arrayOf(habit.id.toString()))
        db.close()
        return success
    }

    fun getHabitsCount(): Int {
        val countQuery = "SELECT * FROM $TABLE_HABITS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(countQuery, null)
        val count = cursor.count
        cursor.close()
        return count
    }
}
