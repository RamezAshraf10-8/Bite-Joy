package com.example.project162.Activity;



import androidx.annotation.NonNull;

import androidx.core.app.ActivityCompat;

import androidx.fragment.app.FragmentActivity;



import android.Manifest;

import android.content.pm.PackageManager;

import android.graphics.Color;

import android.location.Location;

import android.os.Bundle;

import android.widget.Toast;



import com.example.project162.R;

import com.example.project162.databinding.ActivityTrackingOrderBinding;

import com.google.android.gms.location.FusedLocationProviderClient;

import com.google.android.gms.location.LocationServices;

import com.google.android.gms.maps.CameraUpdateFactory;

import com.google.android.gms.maps.GoogleMap;

import com.google.android.gms.maps.OnMapReadyCallback;

import com.google.android.gms.maps.SupportMapFragment;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;

import com.google.android.gms.maps.model.LatLng;

import com.google.android.gms.maps.model.MarkerOptions;

import com.google.android.gms.maps.model.PolylineOptions;

import com.google.android.gms.tasks.OnSuccessListener;

import com.google.android.gms.tasks.Task;



public class TrackingOrderActivity extends FragmentActivity implements OnMapReadyCallback {



    private GoogleMap mMap;

    private ActivityTrackingOrderBinding binding;

    private FusedLocationProviderClient fusedLocationProviderClient;

    private static final int REQUEST_CODE = 101;



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityTrackingOrderBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());



// Initialize FusedLocationProviderClient (The GPS Tool)

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);



// Setup the Map Fragment

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()

                .findFragmentById(R.id.map);

        if (mapFragment != null) {

            mapFragment.getMapAsync(this);

        }



        binding.backBtn.setOnClickListener(v -> finish());

    }



    @Override

    public void onMapReady(@NonNull GoogleMap googleMap) {

        mMap = googleMap;

// When map is ready, try to get the REAL location

        getCurrentLocation();

    }



    private void getCurrentLocation() {

// 1. Check if we have permission

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED

                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {



// If No Permission -> Ask for it

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_CODE);

            return;

        }



// 2. Permission Granted -> Get Location

        mMap.setMyLocationEnabled(true); // Shows the Blue Dot



        Task<Location> task = fusedLocationProviderClient.getLastLocation();

        task.addOnSuccessListener(new OnSuccessListener<Location>() {

            @Override

            public void onSuccess(Location location) {

                if (location != null) {

// We found the device!

                    LatLng userLocation = new LatLng(location.getLatitude(), location.getLongitude());



// Let's pretend the restaurant is slightly offset from you (for the demo)

                    LatLng restaurantLocation = new LatLng(location.getLatitude() + 0.005, location.getLongitude() + 0.005);



// Add Markers

                    mMap.addMarker(new MarkerOptions().position(restaurantLocation).title("Restaurant"));



                    mMap.addMarker(new MarkerOptions().position(userLocation).title("You")

                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));



// Draw Route between You and Restaurant

                    mMap.addPolyline(new PolylineOptions()

                            .add(restaurantLocation, userLocation)

                            .width(10)

                            .color(Color.RED));



// Move Camera to You

                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 15f));



                    Toast.makeText(TrackingOrderActivity.this, "GPS Location Found!", Toast.LENGTH_SHORT).show();



                } else {

                    Toast.makeText(TrackingOrderActivity.this, "GPS is on, but location is null (Try moving in Emulator)", Toast.LENGTH_LONG).show();

                }

            }

        });

    }



// Handle the user clicking "Allow" or "Deny"

    @Override

    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CODE) {

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                getCurrentLocation();

            } else {

                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();

            }

        }

    }

}