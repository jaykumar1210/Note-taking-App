package com.example.plainolnotes;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.location.Location;
import android.net.Uri;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private GPSTracker gpsTracker;
    private Location mLocation;
    Double latitude;
    Double longitude;
    private String noteFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);





//         Uri uri = intent.getParcelableExtra(NotesProvider.CONTENT_ITEM_TYPE);
        if (uri == null) { Toast.makeText(this, "Note unavailable", Toast.LENGTH_SHORT).show(); return; }
        Cursor cursor = getContentResolver().query(uri, DBOpenHelper.ALL_COLUMNS, null, null, null);
        if (cursor == null) return;
        try {
            if (!cursor.moveToFirst()) return;
            String lat = cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.Latitude));
            String lon = cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.Longitude));
            if (lat == null || lon == null) throw new NumberFormatException();
            latitude = Double.valueOf(lat);
            longitude = Double.valueOf(lon);
            if (latitude.isNaN() || longitude.isNaN() || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "No saved location for this note", Toast.LENGTH_LONG).show();
            return;
        } finally { cursor.close(); }
        mMap.addMarker(new MarkerOptions().position(new LatLng(latitude, longitude)).title("Note location"));

        CameraUpdate center=
                CameraUpdateFactory.newLatLng(new LatLng(latitude, longitude));
        CameraUpdate zoom=CameraUpdateFactory.zoomTo(15);

        mMap.moveCamera(center);
        mMap.animateCamera(zoom);
    }
}
