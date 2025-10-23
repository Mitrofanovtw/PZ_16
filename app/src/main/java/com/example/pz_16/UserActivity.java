package com.example.pz_16;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {

    private EditText nameBox, yearBox;
    private Button delButton;
    private DatabaseHelper sqlHelper;
    private SQLiteDatabase db;
    private long userId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        nameBox = findViewById(R.id.name);
        yearBox = findViewById(R.id.year);
        delButton = findViewById(R.id.deleteButton);

        sqlHelper = new DatabaseHelper(this);
        db = sqlHelper.getWritableDatabase();

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            userId = extras.getLong("id");
        }

        if (userId > 0) {
            loadUserData();
        } else {
            delButton.setVisibility(View.GONE);
        }
    }

    private void loadUserData() {
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE + " WHERE " +
                        DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {
            nameBox.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
            yearBox.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_YEAR))));
        }
        cursor.close();
    }

    public void save(View view) {
        String name = nameBox.getText().toString().trim();
        String yearText = yearBox.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
            return;
        }

        if (yearText.isEmpty()) {
            Toast.makeText(this, "Введите год рождения", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int year = Integer.parseInt(yearText);

            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            if (year < 1900 || year > currentYear) {
                Toast.makeText(this, "Год рождения должен быть между 1900 и " + currentYear, Toast.LENGTH_LONG).show();
                return;
            }

            ContentValues cv = new ContentValues();
            cv.put(DatabaseHelper.COLUMN_NAME, name);
            cv.put(DatabaseHelper.COLUMN_YEAR, year);

            if (userId > 0) {
                db.update(DatabaseHelper.TABLE, cv,
                        DatabaseHelper.COLUMN_ID + " = ?",
                        new String[]{String.valueOf(userId)});
                Toast.makeText(this, "Данные обновлены", Toast.LENGTH_SHORT).show();
            } else {
                db.insert(DatabaseHelper.TABLE, null, cv);
                Toast.makeText(this, "Пользователь добавлен", Toast.LENGTH_SHORT).show();
            }

            goHome();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Год рождения должен быть числом", Toast.LENGTH_SHORT).show();
        }
    }

    public void delete(View view) {
        db.delete(DatabaseHelper.TABLE,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)});
        Toast.makeText(this, "Пользователь удален", Toast.LENGTH_SHORT).show();
        goHome();
    }

    private void goHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}