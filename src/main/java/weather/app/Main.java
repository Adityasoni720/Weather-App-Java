package weather.app;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Scanner;

public class Main {

    public static double lat=0, lang=0;
    public static String city;

    public static void main(String[] args) throws IOException {
        System.out.println("Enter City Name");
        Scanner sc = new Scanner(System.in);
         city = sc.nextLine();

        city(city);
        weather();

    }
    public static void city (String city) throws IOException {
        String City_API = "https://geocoding-api.open-meteo.com/v1/search?name="+city+"&count=1";

        URL city_URL = new URL(City_API);

        //City call
        HttpsURLConnection con_city = (HttpsURLConnection) city_URL.openConnection();
        con_city.setRequestMethod("GET");
        con_city.setConnectTimeout(5000);
        con_city.setReadTimeout(5000);


        int responseCode_forCity = con_city.getResponseCode();
        System.out.println(responseCode_forCity);

        BufferedReader br = new BufferedReader(new InputStreamReader(con_city.getInputStream()));
        String line;
        StringBuffer buffer = new StringBuffer();
        while ((line = br.readLine()) != null) {
            buffer.append(line);
        }
        br.close();

        JSONObject obj = new JSONObject(buffer.toString());
        try {
            JSONArray jsonArray = obj.getJSONArray("results");
            JSONObject results = jsonArray.getJSONObject(0);
            lat = results.getDouble("latitude");
            lang = results.getDouble("longitude");
        }catch (Exception e){
            System.out.println("City Not Found");
        }



    }

    public static void weather() throws IOException {
        if (lat>0 && lang>0) {
            String API_URL= "https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lang+"&current_weather=true";
            URL Weather_url = new URL(API_URL);
            //Wather call
            HttpsURLConnection con = (HttpsURLConnection) Weather_url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(5000);
            con.setReadTimeout(5000);


            //Checking Response Code
            int responseCode = con.getResponseCode();
            //To Print Request Code
            System.out.println("Response Code : " + responseCode);

            //ye line ko loop me read krne ke liye
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));

            //isme input store krenge bffuerreasder ka
            String inputLine;

            //isme final me jo response aayga wo store kr lenge
            StringBuffer response = new StringBuffer();

            //while loop jab tk chalgea jab tk buffer reader sara data read nhi kr leta
            while ((inputLine = in.readLine()) != null) {

                // ab respsne jo string buffer se bnaya tha usme input line ka adata store krte jaa eaha
                response.append(inputLine);
            }


            in.close();

            //Convert Data to JSON Object
            JSONObject jsonObject = new JSONObject(response.toString());
            JSONObject getWeather = jsonObject.getJSONObject("current_weather");

            double tem = getWeather.getDouble("temperature");

            System.out.println(city + " Temprature is " + tem);

        }
    }
}