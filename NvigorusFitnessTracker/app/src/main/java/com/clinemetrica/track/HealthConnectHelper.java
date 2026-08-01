package com.clinemetrica.track;

import android.content.Context;
import android.content.SharedPreferences;


import com.google.gson.Gson;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import java.util.HashMap;
import android.util.Log;



class HealthConnectHelper {
    private static final String tag = "HealthConnectHelper";
    private final HashMap <String, List<HashMap<String,String>>> data;
    private SharedPreferences sharedPreferences;
    private final Context context;

    public enum QuantityTypes {
        steps("steps");
        //flights("flights");
        private final String value;
        String getValue() { return this.value;    }
        QuantityTypes(String value){ this.value = value; }
    }

    static class DataItem{
        String dateTime;
        String value;

        DataItem(String dateTime,String value){
            this.dateTime=dateTime;
            this.value=value;
        }

        HashMap<String, String> toDictionary(){
            HashMap<String, String> dictionary = new HashMap<>();
            dictionary.put("dateTime", dateTime);
            dictionary.put("value", value);
            return dictionary;
        }
    }

    HealthConnectHelper(Context nContext) {
        this.context = nContext;
        data = new HashMap<>();

        if (context != null) {
            this.sharedPreferences = context.getSharedPreferences("com.clinemetrica.track", Context.MODE_PRIVATE);

            for (QuantityTypes quantityType : QuantityTypes.values()) {
                data.put(quantityType.getValue(), new ArrayList<>());
            }
        }
    }



    void syncData( HealthConnectSyncSuccessCallback callback) {
        Log.d(tag, "syncData enter");

        resetDataList();
        final String quantityType = QuantityTypes.steps.getValue();

        // if floors are added here we will have a foreach quantity type loop
        updateData(quantityType,
                endDateMillis -> {
                    Log.d(tag, "syncData HealthConnectSuccessCallback onSuccess ");
                    String params = getDataAsJsonString();
                    Log.d(tag, "GHealthConnectSuccessCallback params");
                    Log.d(tag, params);
                    Log.d(tag, "HealthConnectSuccessCallback data");
                    Log.d(tag, data.toString());

                    if (context != null) {
                        Tokens tokens = new Tokens(sharedPreferences);
                        Comm comm = new Comm(context, tokens);

                        comm.post(MainActivity.UrlConstants.usync.getValue(), params, success -> {
                                    saveLastUpdateDate(quantityType, getDateStringFromMillis(endDateMillis - 86400000));
                                    callback.onSuccess(1);
                                }
                        );
                    }
                },

                (errorCode) -> {
                    Log.d(tag, "GHealthConnectFailureCallback onFailure callback ");
                    callback.onSuccess(errorCode);
                }
        );
        Log.d(tag, "syncData exit");
    }


    private void updateData(String quantityType, final HealthConnectSuccessCallback healthConnectSuccessCallback, HealthConnectFailureCallback healthConnectFailureCallback) {
        Log.d(tag," updateData enter");

        String startTimeString= getLastUpdateDate(quantityType) + "T00:00:00";
        String endTimeString = getEndDate() + "T23:59:59";
        LocalDateTime startDate = LocalDateTime.parse(startTimeString);
        LocalDateTime endDate = LocalDateTime.parse(endTimeString);
        HealthConnectSteps healthConnectSteps = new  HealthConnectSteps(context);
        HashMap<Long, Integer> data = healthConnectSteps.stepsCount(startDate,endDate);

        // steps are aggregated by day one date at a time
        // 2025-03-01T00:00:00Z -> {Integer@27899} 6000
        Log.d(tag," startTime " + startTimeString + " endTime " + endTimeString);
        Log.d(tag," hashmap data");
        Log.d(tag, String.valueOf(data));

        if(!data.isEmpty()){
            processDataSet(data);
            healthConnectSuccessCallback.onSuccess(lastDateFromDataSet(data));
        }
        else{
            Log.d(tag, "There was a problem reading the data.");
            healthConnectFailureCallback.onFailure(-1);
        }
        Log.d(tag," updateData exit");
    }

    private Long lastDateFromDataSet(HashMap<Long, Integer> data){
        if( data.isEmpty() ) {
            return 0L;
        }

        List<Long> sortedKeys = new ArrayList<>(data.keySet());
        Collections.sort(sortedKeys);
        return sortedKeys.get(sortedKeys.size() - 1);
    }





    private void processDataSet(HashMap<Long, Integer> dataSet) {
        for (Map.Entry<Long, Integer> entry : dataSet.entrySet()) {
            setDataCount(entry.getKey(), entry.getValue());
        }

        Log.d(tag, "\tdata : " + dataSet);
    }

    private void resetDataList(){
        if(!data.isEmpty()) {
            for (QuantityTypes quantityType : QuantityTypes.values()) {
                if (data.containsKey(quantityType.getValue())) {
                    Objects.requireNonNull(data.get(quantityType.getValue())).clear();
                }
            }
        }
    }



    private String getLastUpdateDate(String quantityTypeName){
        String lastUpdateDate = sharedPreferences.getString(quantityTypeName + "_last_update_date", LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        Log.d(tag, "getLastUpdateDate " + lastUpdateDate);
        return lastUpdateDate;
    }

    private void saveLastUpdateDate(String quantityTypeName, String lastUpdateDate){
        Log.d(tag, "saveLastUpdateDate " + lastUpdateDate);
        sharedPreferences.edit().putString(quantityTypeName + "_last_update_date", lastUpdateDate).apply();
    }

    private void setDataCount(Long date, Integer dataValue){
        Objects.requireNonNull(data.get(QuantityTypes.steps.getValue())).add(formatDataObj(date,dataValue).toDictionary());
    }

    private DataItem formatDataObj(Long date, Integer dataValue){
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(false);
        nf.setMaximumFractionDigits(0);
        nf.setRoundingMode(RoundingMode.FLOOR);
        String value = nf.format(dataValue);

        LocalDate localDate =Instant.ofEpochMilli(date).atZone(ZoneId.systemDefault()).toLocalDate();
        String dateTime = localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return new DataItem(dateTime, value);
    }



    private String getDataAsJsonString(){
        return formatDataAsJsonString();
        // resetDataList(quantityTypeName: quantityTypeName);
        //return dataAsJson;
    }

    private String formatDataAsJsonString(){
        String jsonString = new Gson().toJson(data.get(QuantityTypes.steps.getValue()));
        return "{\"" + QuantityTypes.steps.getValue() + "\":[" +   jsonString + "]}";
    }

    /*
        return millis representing the end of day (start of next day)
        2018-06-18 00:00:00.000 GMT
    */
    private String getEndDate(){
        LocalDate localDate = LocalDate.now().plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return localDate.format(formatter) ;
    }



    private String getDateStringFromMillis(long millis){
        LocalDate date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return date.format(formatter);
    }

}


