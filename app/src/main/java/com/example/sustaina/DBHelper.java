package com.example.sustaina;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DBNAME = "Login.db";

    // Constructor
    public DBHelper(Context context) {
        super(context, DBNAME, null, 3); // Version 3 to support Goals
    }

    @Override
    public void onCreate(SQLiteDatabase MyDB) {
        // 1. Users Table
        MyDB.execSQL("create Table users(email TEXT primary key, name TEXT, password TEXT)");

        // 2. Activities Table
        MyDB.execSQL("create Table activities(id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, type TEXT, notes TEXT, points INTEGER, date TEXT)");

        // 3. Goals Table
        MyDB.execSQL("create Table goals(id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, title TEXT, current_progress INTEGER, target INTEGER, unit TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase MyDB, int i, int i1) {
        MyDB.execSQL("drop Table if exists users");
        MyDB.execSQL("drop Table if exists activities");
        MyDB.execSQL("drop Table if exists goals");
        onCreate(MyDB);
    }

    // ================= USER MANAGEMENT =================

    public Boolean insertData(String email, String name, String password){
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues= new ContentValues();
        contentValues.put("email", email);
        contentValues.put("name", name);
        contentValues.put("password", password);
        long result = MyDB.insert("users", null, contentValues);
        return result != -1;
    }

    public Boolean checkEmail(String email) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        Cursor cursor = MyDB.rawQuery("Select * from users where email = ?", new String[]{email});
        return cursor.getCount() > 0;
    }

    public Boolean checkEmailPassword(String email, String password){
        SQLiteDatabase MyDB = this.getWritableDatabase();
        Cursor cursor = MyDB.rawQuery("Select * from users where email = ? and password = ?", new String[]{email, password});
        return cursor.getCount() > 0;
    }

    // ================= ACTIVITY LOGGING =================

    // 1. Insert Activity (Now includes DATE)
    public Boolean insertActivity(String email, String type, String notes, int points, String date){
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("email", email);
        contentValues.put("type", type);
        contentValues.put("notes", notes);
        contentValues.put("points", points);
        contentValues.put("date", date);
        long result = MyDB.insert("activities", null, contentValues);
        return result != -1;
    }

    // 2. Get User Activities
    public Cursor getUserActivities(String email) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        return MyDB.rawQuery("Select * from activities where email = ? ORDER BY id DESC", new String[]{email});
    }

    // 3. Get Today's Count
    public int getTodayCount(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Count rows where date starts with today's date
        Cursor cursor = db.rawQuery("SELECT count(*) FROM activities WHERE email = ? AND date LIKE ?", new String[]{email, today + "%"});

        int count = 0;
        if(cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ================= GOALS MANAGEMENT =================

    // 1. Add Goal
    public Boolean addGoal(String email, String title, int target, String unit) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("email", email);
        contentValues.put("title", title);
        contentValues.put("current_progress", 0);
        contentValues.put("target", target);
        contentValues.put("unit", unit);
        long result = MyDB.insert("goals", null, contentValues);
        return result != -1;
    }

    // 2. Get Goals
    public Cursor getGoals(String email) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        return MyDB.rawQuery("Select * from goals where email = ?", new String[]{email});
    }

    // 3. Delete Goal
    public void deleteGoal(int id) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        MyDB.delete("goals", "id=?", new String[]{String.valueOf(id)});
    }

    // 4. Update Goal Progress (The Link)
    public boolean updateGoalProgress(String email, String activityType) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean goalCompleted = false;

        // Find goals that match this activity type (e.g., "Recycle" matches "Recycle items")
        String searchTerm = "%" + activityType + "%";

        Cursor cursor = db.rawQuery("SELECT * FROM goals WHERE email = ? AND title LIKE ?", new String[]{email, searchTerm});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                int current = cursor.getInt(3);
                int target = cursor.getInt(4);

                // Increment progress
                int newProgress = current + 1;

                // Update DB
                ContentValues values = new ContentValues();
                values.put("current_progress", newProgress);
                db.update("goals", values, "id=?", new String[]{String.valueOf(id)});

                // Check for completion
                if (current < target && newProgress >= target) {
                    goalCompleted = true;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return goalCompleted;
    }

    // ================= PROFILE PAGE FUNCTIONS (NEW) =================

    // 1. Get User Name
    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select name from users where email = ?", new String[]{email});
        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }
        cursor.close();
        return "User";
    }

    // 2. Calculate Total Points
    public int getTotalPoints(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(points) FROM activities WHERE email = ?", new String[]{email});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    // 3. Get Total Activities Count
    public int getTotalActivitiesCount(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM activities WHERE email = ?", new String[]{email});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    // 4. Delete Account (Users + Activities + Goals)
    public void deleteAccount(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("users", "email = ?", new String[]{email});
        db.delete("activities", "email = ?", new String[]{email});
        db.delete("goals", "email = ?", new String[]{email});
    }
    // ... inside DBHelper.java ...

    // 5. Calculate Login Streak (New Gamification Feature)
    public int getStreak(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Get all unique dates where user logged an activity, sorted new to old
        Cursor cursor = db.rawQuery("SELECT DISTINCT substr(date, 1, 10) as day FROM activities WHERE email = ? ORDER BY day DESC", new String[]{email});
        int streak = 0;
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        java.util.Calendar cal = java.util.Calendar.getInstance();

        // Check if list is empty
        if (!cursor.moveToFirst()) {
            cursor.close();
            return 0;
        }

        // Check if the most recent log is Today or Yesterday.
        String lastLogDate = cursor.getString(0);
        String today = sdf.format(cal.getTime());
        cal.add(java.util.Calendar.DATE, -1);
        String yesterday = sdf.format(cal.getTime());

        if (!lastLogDate.equals(today) && !lastLogDate.equals(yesterday)) {
            cursor.close();
            return 0; // Streak broken
        }

        // Reset calendar to today to start counting
        cal = java.util.Calendar.getInstance();

        do {
            String dbDate = cursor.getString(0);
            String requiredDate = sdf.format(cal.getTime());

            if (dbDate.equals(requiredDate)) {
                streak++;
                cal.add(java.util.Calendar.DATE, -1); // Go back 1 day
            } else {
                // If we found a date but it's not the consecutive day we expected
                // (e.g. we have today, but next row is 3 days ago), stop.
                // Exception: If we just started and dbDate is "Today", we count it.
                if (streak > 0 && !dbDate.equals(sdf.format(cal.getTime()))) {
                    break;
                }
            }
        } while (cursor.moveToNext());

        cursor.close();
        return streak;
    }
    // --- ADMIN FUNCTIONS ---

    // 1. Count All Users
    public int getGlobalUserCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users", null);
        int count = 0;
        if(cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // 2. Count All Logs (Global Impact)
    public int getGlobalLogCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM activities", null);
        int count = 0;
        if(cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // 3. NUCLEAR OPTION: Wipe Everything (Maintenance)
    public void resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM users WHERE email != 'admin@sustaina.com'"); // Keep admin alive
        db.execSQL("DELETE FROM activities");
        db.execSQL("DELETE FROM goals");
    }
    // ... inside DBHelper.java ...

    // Update User Profile (Name Only)
    public boolean updateProfile(String email, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", newName);

        // We update the row where the email matches the logged-in user
        long result = db.update("users", contentValues, "email=?", new String[]{email});
        return result != -1;
    }
}