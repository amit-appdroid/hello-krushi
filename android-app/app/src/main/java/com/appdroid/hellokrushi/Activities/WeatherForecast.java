package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.appdroid.hellokrushi.Adapter.WeatherAdapter;
import com.appdroid.hellokrushi.Holder.WeatherHolder;
import com.appdroid.hellokrushi.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeatherForecast extends AppCompatActivity {

    RecyclerView day1RecyclerView;
    LinearLayoutManager day1Manager;
    WeatherAdapter day1Adapter;
    List<WeatherHolder> dayWeatherList1;

    RecyclerView day2RecyclerView;
    LinearLayoutManager day2Manager;
    WeatherAdapter day2Adapter;
    List<WeatherHolder> dayWeatherList2;

    RecyclerView day3RecyclerView;
    LinearLayoutManager day3Manager;
    WeatherAdapter day3Adapter;
    List<WeatherHolder> dayWeatherList3;

    RecyclerView day4RecyclerView;
    LinearLayoutManager day4Manager;
    WeatherAdapter day4Adapter;
    List<WeatherHolder> dayWeatherList4;

    TextView day1Title, day2Title, day3Title, day4Title;
    Date today, tomorrow, dayAfter, dayLater;
    ImageView back;

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }
    List<List<WeatherHolder>> dayWeatherLists;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Calendar calendar = Calendar.getInstance();
        Log.d("TAG", "todayDate: "+calendar.getTime());
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        today = calendar.getTime();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        tomorrow = calendar.getTime();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        dayAfter = calendar.getTime();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        dayLater = calendar.getTime();
        String date1 = new SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(today);
        String date2= new SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(tomorrow);
        String date3 = new SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(dayAfter);
        String date4 = new SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(dayLater);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);


        setContentView(R.layout.activity_weather_forecast);

        back = findViewById(R.id.back);


        Log.d("TAG", "todayDate: today "+date1);
        Log.d("TAG", "todayDate: tomorrow "+date2);
        Log.d("TAG", "todayDate: dayAfter "+date3);
        Log.d("TAG", "todayDate: dayLater "+date4);
        day1Title = findViewById(R.id.day1Title);
        day2Title = findViewById(R.id.day2Title);
        day3Title = findViewById(R.id.day3Title);
        day4Title = findViewById(R.id.day4Title);

        day1RecyclerView = findViewById(R.id.day1RecyclerView);
        dayWeatherList1 = new ArrayList<>();
        day1Manager = new LinearLayoutManager(this);
        day1Manager.setOrientation(RecyclerView.HORIZONTAL);
        day1RecyclerView.hasFixedSize();
        day1RecyclerView.setLayoutManager(day1Manager);

        day2RecyclerView = findViewById(R.id.day2RecyclerView);
        dayWeatherList2 = new ArrayList<>();
        day2Manager = new LinearLayoutManager(this);
        day2Manager.setOrientation(RecyclerView.HORIZONTAL);
        day2RecyclerView.hasFixedSize();
        day2RecyclerView.setLayoutManager(day2Manager);

        day3RecyclerView = findViewById(R.id.day3RecyclerView);
        dayWeatherList3 = new ArrayList<>();
        day3Manager = new LinearLayoutManager(this);
        day3Manager.setOrientation(RecyclerView.HORIZONTAL);
        day3RecyclerView.hasFixedSize();
        day3RecyclerView.setLayoutManager(day3Manager);

        day4RecyclerView = findViewById(R.id.day4RecyclerView);
        dayWeatherList4 = new ArrayList<>();
        day4Manager = new LinearLayoutManager(this);
        day4Manager.setOrientation(RecyclerView.HORIZONTAL);
        day4RecyclerView.hasFixedSize();
        day4RecyclerView.setLayoutManager(day4Manager);

        dayWeatherList1 = (List<WeatherHolder>) getIntent().getSerializableExtra("dayWeatherData1");
        dayWeatherList2 = (List<WeatherHolder>) getIntent().getSerializableExtra("dayWeatherData2");
        dayWeatherList3 = (List<WeatherHolder>) getIntent().getSerializableExtra("dayWeatherData3");
        dayWeatherList4 = (List<WeatherHolder>) getIntent().getSerializableExtra("dayWeatherData4");

        dayWeatherLists = (List<List<WeatherHolder>>) getIntent().getSerializableExtra("dayWeatherLists");

        Log.d("WeatherForecastTAG", "onCreate: "+date1);

        {
            if (date1.contains("Jan")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.january_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.january_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday) + date1.substring(9) + getString(R.string.january_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.january_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.january_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.january_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.january_weather));
                }
            } else if (date1.contains("Feb")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.february_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.february_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.february_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.february_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.february_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.february_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.february_weather));
                }
            } else if (date1.contains("Mar")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.march_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.march_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.march_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.march_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.march_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.march_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.march_weather));
                }
            } else if (date1.contains("Apr")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.april_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.april_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.april_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.april_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.april_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.april_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.april_weather));
                }
            } else if (date1.contains("May")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.may_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.may_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.may_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.may_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.may_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.may_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.may_weather));
                }
            } else if (date1.contains("Jun")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.june_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.june_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.june_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.june_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.june_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.june_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.june_weather));
                }
            } else if (date1.contains("Jul")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.july_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.july_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.july_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.july_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.july_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.july_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.july_weather));
                }
            } else if (date1.contains("Aug")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.august_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.august_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.august_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.august_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.august_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.august_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.august_weather));
                }
            } else if (date1.contains("Sep")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.september_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.september_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.september_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.september_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.september_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.september_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.september_weather));
                }
            } else if (date1.contains("Oct")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.october_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.october_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.october_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.october_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.october_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.october_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.october_weather));
                }
            } else if (date1.contains("Nov")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.november_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.november_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.november_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.november_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.november_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.november_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.november_weather));
                }
            } else if (date1.contains("Dec")) {
                if (date1.contains("Mon")) {
                    day1Title.setText(getString(R.string.monday) + date1.substring(9) + getString(R.string.december_weather));
                } else if (date1.contains("Tue")) {
                    day1Title.setText(getString(R.string.tuesday) + date1.substring(9) + getString(R.string.december_weather));
                } else if (date1.contains("Wed")) {
                    day1Title.setText(getString(R.string.wednesday)+ date1.substring(9) + getString(R.string.december_weather));
                } else if (date1.contains("Thu")) {
                    day1Title.setText(getString(R.string.thursday) + date1.substring(9) + getString(R.string.december_weather));
                } else if (date1.contains("Fri")) {
                    day1Title.setText(getString(R.string.friday) + date1.substring(9) + getString(R.string.december_weather));
                } else if (date1.contains("Sat")) {
                    day1Title.setText(getString(R.string.saturday) + date1.substring(9) + getString(R.string.december_weather));
                } else if (date1.contains("Sun")) {
                    day1Title.setText(getString(R.string.sunday) + date1.substring(9) + getString(R.string.december_weather));
                }
            }
        }
        {
            if (date2.contains("Jan")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.january_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.january_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.january_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.january_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.january_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.january_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.january_weather));
                }
            } else if (date2.contains("Feb")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.february_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.february_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.february_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.february_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.february_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.february_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.february_weather));
                }
            } else if (date2.contains("Mar")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.march_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.march_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.march_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.march_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.march_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.march_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.march_weather));
                }
            } else if (date2.contains("Apr")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.april_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.april_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.april_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.april_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.april_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.april_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.april_weather));
                }
            } else if (date2.contains("May")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.may_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.may_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.may_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.may_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.may_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.may_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.may_weather));
                }
            } else if (date2.contains("Jun")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.june_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.june_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.june_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.june_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.june_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.june_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.june_weather));
                }
            } else if (date2.contains("Jul")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.july_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.july_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.july_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.july_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.july_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.july_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.july_weather));
                }
            } else if (date2.contains("Aug")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.august_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.august_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.august_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.august_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.august_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.august_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.august_weather));
                }
            } else if (date2.contains("Sep")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.september_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.september_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.september_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.september_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.september_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.september_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.september_weather));
                }
            } else if (date2.contains("Oct")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.october_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.october_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.october_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.october_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.october_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.october_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.october_weather));
                }
            } else if (date2.contains("Nov")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.november_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.november_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.november_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.november_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.november_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.november_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.november_weather));
                }
            } else if (date2.contains("Dec")) {
                if (date2.contains("Mon")) {
                    day2Title.setText(getString(R.string.monday) + date2.substring(9) + getString(R.string.december_weather));
                } else if (date2.contains("Tue")) {
                    day2Title.setText(getString(R.string.tuesday) + date2.substring(9) + getString(R.string.december_weather));
                } else if (date2.contains("Wed")) {
                    day2Title.setText(getString(R.string.wednesday)+ date2.substring(9) + getString(R.string.december_weather));
                } else if (date2.contains("Thu")) {
                    day2Title.setText(getString(R.string.thursday) + date2.substring(9) + getString(R.string.december_weather));
                } else if (date2.contains("Fri")) {
                    day2Title.setText(getString(R.string.friday) + date2.substring(9) + getString(R.string.december_weather));
                } else if (date2.contains("Sat")) {
                    day2Title.setText(getString(R.string.saturday) + date2.substring(9) + getString(R.string.december_weather));
                } else if (date2.contains("Sun")) {
                    day2Title.setText(getString(R.string.sunday) + date2.substring(9) + getString(R.string.december_weather));
                }
            }
        }
        {
            if (date3.contains("Jan")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.january_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.january_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.january_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.january_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.january_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.january_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.january_weather));
                }
            } else if (date3.contains("Feb")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.february_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.february_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.february_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.february_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.february_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.february_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.february_weather));
                }
            } else if (date3.contains("Mar")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.march_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.march_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.march_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.march_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.march_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.march_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.march_weather));
                }
            } else if (date3.contains("Apr")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.april_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.april_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.april_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.april_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.april_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.april_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.april_weather));
                }
            } else if (date3.contains("May")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.may_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.may_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.may_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.may_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.may_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.may_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.may_weather));
                }
            } else if (date3.contains("Jun")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.june_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.june_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.june_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.june_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.june_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.june_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.june_weather));
                }
            } else if (date3.contains("Jul")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.july_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.july_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.july_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.july_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.july_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.july_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.july_weather));
                }
            } else if (date3.contains("Aug")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.august_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.august_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.august_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.august_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.august_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.august_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.august_weather));
                }
            } else if (date3.contains("Sep")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.september_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.september_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.september_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.september_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.september_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.september_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.september_weather));
                }
            } else if (date3.contains("Oct")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.october_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.october_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.october_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.october_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.october_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.october_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.october_weather));
                }
            } else if (date3.contains("Nov")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.november_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.november_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.november_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.november_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.november_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.november_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.november_weather));
                }
            } else if (date3.contains("Dec")) {
                if (date3.contains("Mon")) {
                    day3Title.setText(getString(R.string.monday) + date3.substring(9) + getString(R.string.december_weather));
                } else if (date3.contains("Tue")) {
                    day3Title.setText(getString(R.string.tuesday) + date3.substring(9) + getString(R.string.december_weather));
                } else if (date3.contains("Wed")) {
                    day3Title.setText(getString(R.string.wednesday)+ date3.substring(9) + getString(R.string.december_weather));
                } else if (date3.contains("Thu")) {
                    day3Title.setText(getString(R.string.thursday) + date3.substring(9) + getString(R.string.december_weather));
                } else if (date3.contains("Fri")) {
                    day3Title.setText(getString(R.string.friday) + date3.substring(9) + getString(R.string.december_weather));
                } else if (date3.contains("Sat")) {
                    day3Title.setText(getString(R.string.saturday) + date3.substring(9) + getString(R.string.december_weather));
                } else if (date3.contains("Sun")) {
                    day3Title.setText(getString(R.string.sunday) + date3.substring(9) + getString(R.string.december_weather));
                }
            }
        }
        {
            if (date4.contains("Jan")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.january_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.january_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.january_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.january_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.january_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.january_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.january_weather));
                }
            } else if (date4.contains("Feb")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.february_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.february_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.february_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.february_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.february_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.february_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.february_weather));
                }
            } else if (date4.contains("Mar")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.march_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.march_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.march_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.march_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.march_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.march_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.march_weather));
                }
            } else if (date4.contains("Apr")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.april_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.april_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.april_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.april_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.april_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.april_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.april_weather));
                }
            } else if (date4.contains("May")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.may_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.may_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.may_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.may_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.may_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.may_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.may_weather));
                }
            } else if (date4.contains("Jun")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.june_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.june_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.june_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.june_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.june_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.june_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.june_weather));
                }
            } else if (date4.contains("Jul")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.july_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.july_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.july_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.july_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.july_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.july_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.july_weather));
                }
            } else if (date4.contains("Aug")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.august_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.august_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.august_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.august_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.august_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.august_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.august_weather));
                }
            } else if (date4.contains("Sep")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.september_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.september_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.september_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.september_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.september_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.september_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.september_weather));
                }
            } else if (date4.contains("Oct")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.october_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.october_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.october_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.october_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.october_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.october_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.october_weather));
                }
            } else if (date4.contains("Nov")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.november_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.november_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.november_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.november_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.november_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.november_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.november_weather));
                }
            } else if (date4.contains("Dec")) {
                if (date4.contains("Mon")) {
                    day4Title.setText(getString(R.string.monday) + date4.substring(9) + getString(R.string.december_weather));
                } else if (date4.contains("Tue")) {
                    day4Title.setText(getString(R.string.tuesday) + date4.substring(9) + getString(R.string.december_weather));
                } else if (date4.contains("Wed")) {
                    day4Title.setText(getString(R.string.wednesday)+ date4.substring(9) + getString(R.string.december_weather));
                } else if (date4.contains("Thu")) {
                    day4Title.setText(getString(R.string.thursday) + date4.substring(9) + getString(R.string.december_weather));
                } else if (date4.contains("Fri")) {
                    day4Title.setText(getString(R.string.friday) + date4.substring(9) + getString(R.string.december_weather));
                } else if (date4.contains("Sat")) {
                    day4Title.setText(getString(R.string.saturday) + date4.substring(9) + getString(R.string.december_weather));
                } else if (date4.contains("Sun")) {
                    day4Title.setText(getString(R.string.sunday) + date4.substring(9) + getString(R.string.december_weather));
                }
            }
        }

        for (List<WeatherHolder> list : dayWeatherLists) {

        }

        for (int i = 0;i<dayWeatherLists.size();i++){
            if (i==0){
                day1Adapter = new WeatherAdapter(this, dayWeatherLists.get(i));
                day1RecyclerView.setAdapter(day1Adapter);
            } if (i==1){
                day2Adapter = new WeatherAdapter(this, dayWeatherLists.get(i));
                day2RecyclerView.setAdapter(day2Adapter);
            }if (i==2){
                day3Adapter = new WeatherAdapter(this, dayWeatherLists.get(i));
                day3RecyclerView.setAdapter(day3Adapter);
            } if (i==3){
                day4Adapter = new WeatherAdapter(this, dayWeatherLists.get(i));
                day4RecyclerView.setAdapter(day4Adapter);
            }
        }


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

    }
}