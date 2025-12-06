package com.example.project;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    myDBHelper myHelper; // DB 헬퍼 선언
    EditText edtDiary;
    Button btnSave, btnDelete;
    CalendarView cv;
    SQLiteDatabase sqlDB; // DB 객체

    String fileName; // 날짜를 파일명이 아닌 DB의 Key로 사용 (예: "2023_10_25")

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("My Diary");

        cv = findViewById(R.id.calendarView);
        edtDiary = findViewById(R.id.edtDiary);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        // DB 헬퍼 초기화 (DB 이름: myDiaryDB)
        myHelper = new myDBHelper(this);

        // 오늘 날짜 설정
        Calendar cal = Calendar.getInstance();
        int cYear = cal.get(Calendar.YEAR);
        int cMonth = cal.get(Calendar.MONTH);
        int cDay = cal.get(Calendar.DAY_OF_MONTH);

        fileName = cYear + "_" + (cMonth + 1) + "_" + cDay;

        // 앱 실행 시 오늘 날짜 일기 가져오기
        String content = readDiary(fileName);
        edtDiary.setText(content);

        // 날짜 변경 리스너
        cv.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                fileName = year + "_" + (month + 1) + "_" + dayOfMonth;
                String content = readDiary(fileName);
                edtDiary.setText(content);
            }
        });

        // 저장 버튼 클릭 (INSERT 또는 UPDATE)
        btnSave.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                sqlDB = myHelper.getWritableDatabase();
                String content = edtDiary.getText().toString();

                // 기존에 일기가 있는지 확인
                Cursor cursor = sqlDB.rawQuery("SELECT content FROM myDiaryTBL WHERE diaryDate = '" + fileName + "';", null);

                if (cursor.getCount() > 0) {
                    // 이미 있으면 수정(UPDATE)
                    sqlDB.execSQL("UPDATE myDiaryTBL SET content = '" + content + "' WHERE diaryDate = '" + fileName + "';");
                    Toast.makeText(getApplicationContext(), "수정 완료!", Toast.LENGTH_SHORT).show();
                } else {
                    // 없으면 새로 입력(INSERT)
                    sqlDB.execSQL("INSERT INTO myDiaryTBL VALUES ('" + fileName + "', '" + content + "');");
                    Toast.makeText(getApplicationContext(), "저장 완료!", Toast.LENGTH_SHORT).show();
                }

                cursor.close();
                sqlDB.close();
                btnSave.setText("수정하기");
            }
        });

        // 삭제 버튼 클릭
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sqlDB = myHelper.getWritableDatabase();
                sqlDB.execSQL("DELETE FROM myDiaryTBL WHERE diaryDate = '" + fileName + "';");
                sqlDB.close();

                Toast.makeText(getApplicationContext(), "삭제됨", Toast.LENGTH_SHORT).show();
                edtDiary.setText("");
                edtDiary.setHint("일정이 없습니다.");
                btnSave.setText("새로 저장");
            }
        });
    }

    // DB에서 일정을 읽어오는 메소드
    String readDiary(String fName) {
        String diaryStr = null;
        sqlDB = myHelper.getReadableDatabase();

        Cursor cursor;
        // 해당 날짜의 일기 조회
        cursor = sqlDB.rawQuery("SELECT content FROM myDiaryTBL WHERE diaryDate = '" + fName + "';", null);

        if (cursor.moveToFirst()) {
            diaryStr = cursor.getString(0); // 첫 번째 컬럼(content) 가져오기
            btnSave.setText("수정하기");
        } else {
            edtDiary.setHint("일정이 없습니다.");
            btnSave.setText("새로 저장");
            diaryStr = "";
        }

        cursor.close();
        sqlDB.close();
        return diaryStr;
    }

    // SQLiteHelper 클래스 정의 (Self1202.java 참고)
    public class myDBHelper extends SQLiteOpenHelper {
        public myDBHelper(Context context) {
            super(context, "myDiaryDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // 날짜(diaryDate)를 기본키로 하는 테이블 생성
            db.execSQL("CREATE TABLE myDiaryTBL ( diaryDate CHAR(20) PRIMARY KEY, content VARCHAR(500));");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS myDiaryTBL");
            onCreate(db);
        }
    }
}