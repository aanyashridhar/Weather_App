package com.example.weatherproject;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

public class MainActivity extends AppCompatActivity {
    String key = "7da3f0f984ff1514485fe0edd36193a0";
    String zip = "08852";
    int current = 0;
    EditText zipText;
    TextView tempText;
    TextView timeText;
    TextView locationText;
    TextView descText;
    ImageView img;
    SeekBar seekBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        zipText = findViewById(R.id.zipText);
        tempText = findViewById(R.id.tempText);
        timeText = findViewById(R.id.timeText);
        locationText = findViewById(R.id.locationText);
        descText = findViewById(R.id.descText);
        img = findViewById(R.id.imageView);
        seekBar = findViewById(R.id.seekBar);

        AsyncThread thread = new AsyncThread();
        thread.execute();

        zipText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                zip = charSequence.toString(); //the string
            }

            @Override
            public void afterTextChanged(Editable editable) {
                AsyncThread thread = new AsyncThread();
                thread.execute();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                current = i;
                AsyncThread thread = new AsyncThread();
                thread.execute();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
    }

    public class AsyncThread extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://api.openweathermap.org/data/2.5/forecast?zip=" + zip + ",us&appid=" + key);
                URLConnection connection = url.openConnection();
                InputStream stream = connection.getInputStream();
                InputStreamReader streamReader = new InputStreamReader(stream);
                BufferedReader reader = new BufferedReader(streamReader);
                StringBuilder builder = new StringBuilder();

                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                reader.close();

                return builder.toString();
            }
            catch (Exception e) {
                Log.e("ERROR", e.toString());
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            JSONObject data = null;
            try {
                data = new JSONObject(result);
                Log.d("TAG", data.toString());

                String temp = data.getJSONArray("list").getJSONObject(current).getJSONObject("main").getString("temp");
                int formattedTemp = (int)Math.round((Double.parseDouble(temp) - 273.15) * (9/5) + 32);
                tempText.setText(Integer.toString(formattedTemp) + "°F");

                String time = data.getJSONArray("list").getJSONObject(current).getString("dt");
                String formattedTime = new java.text.SimpleDateFormat("MMM d, h:mma").format(new java.util.Date (Long.valueOf(time)*1000));
                timeText.setText(formattedTime);

                String hour = new java.text.SimpleDateFormat("hh").format(new java.util.Date (Long.valueOf(time)*1000));
                switch (hour) {
                    case "01":
                        seekBar.setThumb(getResources().getDrawable(R.drawable.clockone, null));
                        break;
                    case "04":
                        seekBar.setThumb(getResources().getDrawable(R.drawable.clockfour, null));
                        break;
                    case "07":
                        seekBar.setThumb(getResources().getDrawable(R.drawable.clockseven, null));
                        break;
                    case "10":
                        seekBar.setThumb(getResources().getDrawable(R.drawable.clockten, null));
                        break;
                }

                String location = data.getJSONObject("city").getString("name") + ", " + data.getJSONObject("city").getString("country");
                locationText.setText(location);

                String desc1 = data.getJSONArray("list").getJSONObject(current).getJSONObject("main").getString("feels_like");
                int formattedDesc1 = (int)Math.round((Double.parseDouble(desc1) - 273.15) * (9/5) + 32);
                String desc2 = data.getJSONArray("list").getJSONObject(current).getJSONArray("weather").getJSONObject(0).getString("description");
                String formattedDesc2 = desc2.substring(0, 1).toUpperCase() + desc2.substring(1);
                descText.setText("Feels like " + Integer.toString(formattedDesc1) + "°F. " + formattedDesc2 + ".");

                switch (desc2) {
                    case "thunderstorm with light rain":
                    case "thunderstorm with rain":
                    case "thunderstorm with heavy rain":
                    case "light thunderstorm":
                    case "thunderstorm":
                    case "heavy thunderstorm":
                    case "ragged thunderstorm":
                    case "thunderstorm with light drizzle":
                    case "thunderstorm with drizzle":
                    case "thunderstorm with heavy drizzle":
                        img.setImageResource(R.drawable.thunderstorm);
                        break;
                    case "light intensity drizzle":
                    case "drizzle":
                    case "heavy intensity drizzle":
                    case "light intensity drizzle rain":
                    case "drizzle rain":
                    case "heavy intensity drizzle rain":
                    case "shower rain and drizzle":
                    case "heavy shower rain and drizzle":
                    case "shower drizzle":
                    case "light intensity shower rain":
                    case "shower rain":
                    case "heavy intensity shower rain":
                    case "ragged shower rain":
                        img.setImageResource(R.drawable.drizzle);
                        break;
                    case "light rain":
                    case "moderate rain":
                    case "heavy intensity rain":
                    case "very heavy rain":
                    case "extreme rain":
                        img.setImageResource(R.drawable.rain);
                        break;
                    case "light snow":
                    case "snow":
                    case "heavy snow":
                    case "sleet":
                    case "light shower sleet":
                    case "shower sleet":
                    case "light rain and snow":
                    case "rain and snow":
                    case "light shower snow":
                    case "shower snow":
                    case "heavy shower snow":
                        img.setImageResource(R.drawable.snow);
                        break;
                    case "mist":
                    case "smoke":
                    case "haze":
                    case "sand/dust whirls":
                    case "fog":
                    case "sand":
                    case "dust":
                    case "volcanic ash":
                    case "squalls":
                    case "tornado":
                        img.setImageResource(R.drawable.atmosphere);
                        break;
                    case "clear sky":
                        img.setImageResource(R.drawable.clear);
                        break;
                    case "few clouds":
                    case "scattered clouds":
                    case "broken clouds":
                    case "overcast clouds":
                        img.setImageResource(R.drawable.clouds);
                        break;
                }
            }
            catch (Exception e) {
                Log.e("ERROR", e.toString());
                if (zip.length() >= 5) {
                    tempText.setText("Please enter a valid zip code.");
                }
            }
        }
    }
}