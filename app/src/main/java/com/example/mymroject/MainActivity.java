package com.example.mymroject;



import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.EditText;
import android.graphics.Color;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import java.util.ArrayList;
import java.util.List;
import android.net.Uri;
import android.widget.ImageView;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import android.widget.PopupMenu;
import java.util.Map;
import java.util.HashMap;
import android.view.MenuItem;
import android.graphics.drawable.BitmapDrawable;





public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private SearchView searchView;

    private final List<TouristPlace> places = new ArrayList<>();
    private boolean isFiltered = false;
    private String selectedGovernorate = null;
    private Map<String, Marker> markersMap = new HashMap<>();
    private DatabaseHelper dbHelper; // 🟢 قاعدة البيانات
    private static final Map<String, String> GOVERNORATES_MAP = new HashMap<>();
    static {
        GOVERNORATES_MAP.put("Muscat", "Muscat");
        GOVERNORATES_MAP.put("Dhofar", "Dhofar");
        GOVERNORATES_MAP.put("North Batinah", "North Batinah");
        GOVERNORATES_MAP.put("South Batinah", "South Batinah");
        GOVERNORATES_MAP.put("Al Dakhiliyah", "Al Dakhiliyah");
        GOVERNORATES_MAP.put("North Sharqiyah", "North Sharqiyah");
        GOVERNORATES_MAP.put("South Sharqiyah", "South Sharqiyah");
        GOVERNORATES_MAP.put("Musandam", "Musandam");
        GOVERNORATES_MAP.put("Al Wusta", "Al Wusta");
        GOVERNORATES_MAP.put("Al Dhahirah", "Al Dhahirah");
        GOVERNORATES_MAP.put("Al Buraymi", "Al Buraymi");
    }


    private Bitmap getSmallMarkerBitmap(String iconUri) {
        if (iconUri == null || iconUri.trim().isEmpty()) {
            return BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
        }

        // محاولة 1: إذا كان Resource ID (الصور القديمة)
        try {
            int resId = Integer.parseInt(iconUri.trim());
            Bitmap bmp = BitmapFactory.decodeResource(getResources(), resId);
            if (bmp != null) {
                return Bitmap.createScaledBitmap(bmp, 128, 128, false);
            }
        } catch (Exception e) {
            // ليس رقم → URI جديد
        }

        // محاولة 2: إذا كان URI من المعرض (الصور الجديدة)
        try {
            Bitmap bmp = BitmapFactory.decodeStream(
                    getContentResolver().openInputStream(Uri.parse(iconUri)));
            if (bmp != null) {
                return Bitmap.createScaledBitmap(bmp, 128, 128, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // fallback نهائي
        return BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        ImageView menuButton = findViewById(R.id.menuButton);

        // Popup menu for governorates
        menuButton.setOnClickListener(v -> {
                    PopupMenu popup = new PopupMenu(MainActivity.this, v);

                    // Add governorates
                    popup.getMenu().add("Muscat");
                    popup.getMenu().add("Dhofar");
                    popup.getMenu().add("North Batinah");
                    popup.getMenu().add("South Batinah");
                    popup.getMenu().add("Al Dakhiliyah");
                    popup.getMenu().add("North Sharqiyah");
                    popup.getMenu().add("South Sharqiyah");
                    popup.getMenu().add("Musandam");
                    popup.getMenu().add("Al Wusta");
                    popup.getMenu().add("Al Dhahirah");
                    popup.getMenu().add("Al Buraymi");

                    // 🟢 خيار Log out في النهاية
                    MenuItem logoutItem = popup.getMenu().add("Log out");
            // نصغّر الأيقونة إلى 24×24 بكسل
            Bitmap smallIcon = Bitmap.createScaledBitmap(
                    BitmapFactory.decodeResource(getResources(), R.drawable.logout),
                    24, // العرض
                    24, // الطول
                    false
            );
            // نعيّن الأيقونة المصغّرة للعنصر
            logoutItem.setIcon(new BitmapDrawable(getResources(), smallIcon));

            try {
                java.lang.reflect.Field mFieldPopup = popup.getClass().getDeclaredField("mPopup");
                mFieldPopup.setAccessible(true);
                Object mPopup = mFieldPopup.get(popup);
                mPopup.getClass()
                        .getDeclaredMethod("setForceShowIcon", boolean.class)
                        .invoke(mPopup, true);
            } catch (Exception e) {
                e.printStackTrace();
            }




            // Handle item click
                    popup.setOnMenuItemClickListener(item -> {
                        String title = item.getTitle().toString();

                        if (title.equals("Log out")) {
                            // 🟢 عند الضغط على Log out → يخرج من التطبيق كامل
                            finishAffinity();
                            System.exit(0);
                            return true;
                        } else {
                            // 🟢 باقي المحافظات
                            selectedGovernorate = title; // خزني المحافظة المختارة
                            filterPlacesByGovernorate(selectedGovernorate); // فلتر المحافظات العادي
                            return true;
                        }
                    });



            popup.show();
        });




        searchView = findViewById(R.id.searchView);

        ImageView iconCultural = findViewById(R.id.iconCultural);
        ImageView iconBeach = findViewById(R.id.iconBeach);
        ImageView iconAdventure = findViewById(R.id.iconAdventure);
        ImageView iconNatural = findViewById(R.id.iconNatural);

        // عند الضغط على كل أيقونة → فلترة حسب النوع أو المحافظة + النوع
        iconCultural.setOnClickListener(v -> {
            if (selectedGovernorate != null) {
                // إذا فيه محافظة مختارة → فلتر مركّب
                filterPlacesByGovernorateAndType(selectedGovernorate, "Cultural Sites");
            } else {
                // إذا ما فيه محافظة → فلتر الأنواع فقط
                filterPlacesByType("Cultural Sites");
            }
        });

        iconBeach.setOnClickListener(v -> {
            if (selectedGovernorate != null) {
                filterPlacesByGovernorateAndType(selectedGovernorate, "Beach Sites");
            } else {
                filterPlacesByType("Beach Sites");
            }
        });

        iconAdventure.setOnClickListener(v -> {
            if (selectedGovernorate != null) {
                filterPlacesByGovernorateAndType(selectedGovernorate, "Adventure Sites");
            } else {
                filterPlacesByType("Adventure Sites");
            }
        });

        iconNatural.setOnClickListener(v -> {
            if (selectedGovernorate != null) {
                filterPlacesByGovernorateAndType(selectedGovernorate, "Natural Sites");
            } else {
                filterPlacesByType("Natural Sites");
            }
        });


        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // 🟢 جلب الأماكن من قاعدة البيانات مباشرة
        dbHelper = new DatabaseHelper(this);
        places.clear();
        places.addAll(dbHelper.getAllPlaces());

        if (places.isEmpty()) {
            prepareTouristPlaces(); // fallback إذا ما فيه بيانات
        }


        // 🟢 زر الرجوع الذكي (3 حالات)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isFiltered) {
                    // 🟢 إذا فيه محافظة + نوع → رجع للفلتر محافظة فقط
                    if (selectedGovernorate != null) {
                        filterPlacesByGovernorate(selectedGovernorate);
                        // بعد أول رجوع، نخلي selectedGovernorate = null عشان المرة الثانية ترجع كل الماركرات
                        selectedGovernorate = null;
                    } else {
                        // 🟢 إذا فلتر نوع أو محافظة فقط → رجع كل الماركرات
                        showAllPlaces();
                    }
                } else {
                    // إذا ما في فلترة → يفتح صفحة Login
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        });

    } // ← هنا ينتهي onCreate()

    // 🟢 الدالة خارج onCreate
    private void showAllPlaces() {
        if (mMap == null) return;
        mMap.clear();
        addMarkersToMap();
        isFiltered = false; // رجع الحالة إلى غير فلترة
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        LatLng omanCenter = new LatLng(23.5859, 58.4059);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(omanCenter, 7f));

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        // 🟢 استخدم فقط هذه
        addMarkersToMap();
        setupSearchView();

        // عند النقر على الماركر → يفتح صفحة التفاصيل
        mMap.setOnMarkerClickListener(marker -> {
            TouristPlace place = (TouristPlace) marker.getTag();
            if (place != null) {
                Intent intent = new Intent(MainActivity.this, PlaceDetailActivity.class);
                intent.putExtra("place_name", place.getName());
                intent.putExtra("place_type", place.getType());
                intent.putExtra("place_description", place.getDescription());
                intent.putExtra("place_image", place.getLargeImageUri());
                intent.putExtra("lat", place.getLat());
                intent.putExtra("lng", place.getLng());
                startActivity(intent);
            }
            return true;
        });
    }


    private void addMarkersToMap() {
        for (TouristPlace place : places) {
            LatLng position = new LatLng(place.getLat(), place.getLng());

            Bitmap smallMarker = null;
            String iconUri = place.getSmallIconUri();

            if (iconUri != null && !iconUri.isEmpty()) {
                try {
                    // إذا القيمة رقم (Resource ID)
                    int resId = Integer.parseInt(iconUri);
                    smallMarker = Bitmap.createScaledBitmap(
                            BitmapFactory.decodeResource(getResources(), resId),
                            128, 128, false
                    );
                } catch (NumberFormatException e) {
                    // إذا القيمة URI من المعرض
                    try {
                        smallMarker = BitmapFactory.decodeStream(
                                getContentResolver().openInputStream(Uri.parse(iconUri))
                        );
                        if (smallMarker != null) {
                            smallMarker = Bitmap.createScaledBitmap(smallMarker, 128, 128, false);
                        }
                    } catch (Exception ex) {
                        // fallback إذا صار خطأ
                        smallMarker = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
                    }
                }
            } else {
                // fallback إذا ما فيه صورة
                smallMarker = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
            }


            Marker marker = mMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(place.getName())
                    .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));

            if (marker != null) {
                marker.setTag(place);
                markersMap.put(place.getName(), marker);
            }
        }
    }



    private void setupSearchView() {
        // الوصول إلى EditText الداخلي
        int id = searchView.getContext().getResources()
                .getIdentifier("android:id/search_src_text", null, null);
        EditText searchEditText = searchView.findViewById(id);

        if (searchEditText != null) {
            searchEditText.setTextColor(Color.BLACK);
            searchEditText.setHintTextColor(Color.GRAY);
            searchEditText.setBackgroundColor(Color.WHITE);

            // تقليل المسافة إلى الحد الأقصى
            searchEditText.setPadding(2, 0, 0, 0);        // أقل قيمة ممكنة
            searchEditText.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        }

        /// 🔥 الحل القوي لإخفاء أيقونة العدسة
        searchView.setIconifiedByDefault(false);

        try {
            // طريقة 1
            int magId = searchView.getContext().getResources()
                    .getIdentifier("android:id/search_mag_icon", null, null);
            ImageView magIcon = searchView.findViewById(magId);
            if (magIcon != null) {
                magIcon.setVisibility(View.GONE);
                magIcon.setImageDrawable(null);
            }

            // طريقة 2 (أقوى)
            searchView.findViewById(androidx.appcompat.R.id.search_mag_icon)
                    .setVisibility(View.GONE);

        } catch (Exception e) {
            e.printStackTrace();
        }

        // زر الإغلاق
        int closeIconId = searchView.getContext().getResources()
                .getIdentifier("android:id/search_close_btn", null, null);
        ImageView closeIcon = searchView.findViewById(closeIconId);
        if (closeIcon != null) {
            closeIcon.setColorFilter(Color.GRAY);
        }

        // إعداد البحث
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterAndZoomToMarkers(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterAndZoomToMarkers(newText);
                return false;
            }
        });
    }


    private void filterAndZoomToMarkers(String query) {
        if (mMap == null) return;

        String q = query.toLowerCase().trim();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        boolean hasResults = false;

        for (TouristPlace place : places) {
            Marker marker = markersMap.get(place.getName()); // 🟢 استرجع الماركر من HashMap
            if (marker != null) {
                if (place.getName().toLowerCase().contains(q) ||
                        place.getType().toLowerCase().contains(q) ||
                        place.getDescription().toLowerCase().contains(q)) {

                    marker.setVisible(true); // أظهر الماركر
                    builder.include(marker.getPosition());
                    hasResults = true;
                } else {
                    marker.setVisible(false); // أخفي الماركر
                }
            }
        }

        if (hasResults) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
        } else if (!query.isEmpty()) {
            Toast.makeText(this, "No places found for: " + query, Toast.LENGTH_SHORT).show();
        }
    }


    private void filterPlacesByType(String type) {
        if (mMap == null) return;

        mMap.clear();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        boolean hasResults = false;

        for (TouristPlace place : places) {
            if (place.getType().equalsIgnoreCase(type)) {
                LatLng position = new LatLng(place.getLat(), place.getLng());

                Bitmap smallMarker = getSmallMarkerBitmap(place.getSmallIconUri());

                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(place.getName())
                        .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));

                if (marker != null) {
                    marker.setTag(place);
                }

                builder.include(position);
                hasResults = true;
            }
        }

        if (hasResults) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
            isFiltered = true;
        } else {
            Toast.makeText(this, "No places found for: " + type, Toast.LENGTH_SHORT).show();
        }
    }

    // Filter by governorate
    private void filterPlacesByGovernorate(String governorate) {
        if (mMap == null) return;

        // 🟢 تنظيف النصوص ومطابقة مع القائمة الثابتة
        String normalizedGov = governorate.trim().toLowerCase();
        for (String g : GOVERNORATES_MAP.keySet()) {
            if (g.toLowerCase().equals(normalizedGov)) {
                normalizedGov = g; // استخدم الاسم الموحد من القائمة
                break;
            }
        }

        mMap.clear();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        boolean hasResults = false;

        for (TouristPlace place : places) {
            if (place.getGovernorate() != null &&
                    place.getGovernorate().trim().equalsIgnoreCase(normalizedGov)) { // 🟢 هنا التغيير

                LatLng position = new LatLng(place.getLat(), place.getLng());

                Bitmap smallMarker = getSmallMarkerBitmap(place.getSmallIconUri());

                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(place.getName())
                        .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));

                if (marker != null) {
                    marker.setTag(place);
                }

                builder.include(position);
                hasResults = true;
            }
        }

        if (hasResults) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
            isFiltered = true;
        } else {
            Toast.makeText(this, "No places found in: " + normalizedGov, Toast.LENGTH_SHORT).show();
        }
    }

    private void filterPlacesByGovernorateAndType(String governorate, String type) {
        if (mMap == null) return;
        mMap.clear();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        boolean hasResults = false;

        for (TouristPlace place : places) {
            if (place.getGovernorate().trim().equalsIgnoreCase(governorate.trim()) &&
                    place.getType().equalsIgnoreCase(type.trim())) {

                LatLng position = new LatLng(place.getLat(), place.getLng());
                Bitmap smallMarker = getSmallMarkerBitmap(place.getSmallIconUri());
                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(place.getName())
                        .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));
                if (marker != null) marker.setTag(place);
                builder.include(position);
                hasResults = true;
            }
        }

        if (hasResults) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
            isFiltered = true;
        }
    }





    private void prepareTouristPlaces() {
        places.clear();

        // Cultural Sites
        places.add(new TouristPlace("Nizwa Fort", "Cultural Sites", 22.9332, 57.5302,
                "The largest fort in Oman and one of the most famous historical landmarks. "
                        + "Built in the 17th century by Imam Sultan bin Saif Al Ya’rubi, it served as a political and military stronghold. "
                        + "The fort is renowned for its massive circular tower, defensive architecture, and underground chambers. "
                        + "It also contains exhibits of traditional weaponry, manuscripts, and Omani heritage, making it a cultural hub. "
                        + "Entry: Paid - 5 OMR. Opening hours: Sat-Thu 8:00 AM - 8:00 PM, Friday 8:00 AM - 11:00 AM & 2:00 PM - 8:00 PM.",
                R.drawable.castle, R.drawable.nizwafort, "Al Dakhiliyah"));


        places.add(new TouristPlace("Jabrin Castle", "Cultural Sites", 22.9153, 57.2493,
                "Constructed in 1670, Jabrin Castle is celebrated for its beautiful decorations and Islamic architecture. "
                        + "It was originally built as a palace and later became a center for learning, especially Islamic law, astronomy, and medicine. "
                        + "The castle features intricately painted ceilings, carved wooden doors, and hidden passages. "
                        + "Visitors can explore its classrooms, prayer halls, and royal chambers. "
                        + "Entry: Paid - 5 OMR. Opening hours: Sat-Thu 8:00 AM - 8:00 PM, Friday 8:00 AM - 11:00 AM & 2:00 PM - 8:00 PM.",
                R.drawable.castle, R.drawable.jabrincastle,"Al Dakhiliyah"));


        places.add(new TouristPlace("Sultan Qaboos Grand Mosque", "Cultural Sites", 23.5838, 58.3887,
                "One of the largest mosques in the region, accommodating over 20,000 worshippers. "
                        + "It is famous for its stunning Persian carpet, which is one of the largest hand-woven carpets in the world, "
                        + "and its grand chandelier adorned with Swarovski crystals. "
                        + "The mosque combines modern Islamic architecture with traditional Omani design, "
                        + "and it is open to visitors of all faiths to promote cultural understanding. "
                        + "Entry: Free. Opening hours: Sat-Thu 8:00 AM - 11:00 AM & 2:00 PM - 5:00 PM (Closed on Friday).",
                R.drawable.castle, R.drawable.sultanqaboos, "Muscat"));


        places.add(new TouristPlace("Bait Al Marah Fort", "Cultural Sites", 23.5836, 56.5401,
                "A historic fort dating back to the 17th century, strategically built to protect trade routes. "
                        + "It showcases traditional Omani defensive architecture with watchtowers and thick walls. "
                        + "The fort also reflects the lifestyle of Omani rulers, with living quarters, storage rooms, and weapon displays. "
                        + "It remains a symbol of resilience and heritage in the region. "
                        + "Entry: Paid - 3 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.baitalmarah, "Al Dhahirah"));


        places.add(new TouristPlace("Sumhuram Archaeological Park", "Cultural Sites", 17.0190, 54.4500,
                "Sumhuram Archaeological Park contains the ruins of an ancient port city linked to the frankincense trade. "
                        + "It offers insight into Oman’s rich history and was once a thriving hub for merchants and sailors. "
                        + "Visitors can explore stone walls, gates, and temples, while learning about the UNESCO-listed Land of Frankincense. "
                        + "The site also provides panoramic views of Khor Rori lagoon, combining archaeology with natural beauty. "
                        + "Entry: Paid - 5 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.sumharam,"Dhofar"));


        places.add(new TouristPlace("Taqah Castle", "Cultural Sites", 17.0450, 54.4000,
                "Taqah Castle is a historic fort built in the 19th century, showcasing traditional Omani architecture. "
                        + "It served as a residence for local rulers and now functions as a museum displaying artifacts, weaponry, and household items. "
                        + "Visitors can explore its towers, courtyards, and exhibition halls, gaining insight into Dhofar’s heritage and lifestyle. "
                        + "The castle is located in the town of Taqah, offering easy access for cultural tours. "
                        + "Entry: Paid - 3 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.taqahcastle,"Dhofar"));


        places.add(new TouristPlace("Al Ayjah Lighthouse - Sur", "Cultural Sites", 22.5660, 59.5280,
                "Al Ayjah Lighthouse is a historic landmark in Sur, built to guide ships along Oman’s coast. "
                        + "It offers panoramic views of Sur’s old town, dhow shipyards, and the Arabian Sea. "
                        + "Visitors can explore the surrounding traditional neighborhoods and learn about Sur’s maritime heritage. "
                        + "Entry: Free (Exterior viewing). Open 24 hours.",
                R.drawable.castle, R.drawable.alayjah,"South Sharqiyah"));


        places.add(new TouristPlace("Jabal Al-Hawra (Yanqul State)", "Cultural Sites", 23.6000, 56.8000,
                "Jabal Al-Hawra in Yanqul is a historic mountain site known for its ancient settlements. "
                        + "It reflects Oman’s heritage with ruins, old pathways, and traditional stone houses. "
                        + "The site is believed to have been a strategic lookout point in ancient times, offering views across valleys and trade routes. "
                        + "Visitors can explore the mountain trails, discover remnants of old villages, and learn about the history of Yanqul through oral traditions preserved by locals. "
                        + "Entry: Free. Open 24 hours (Outdoor site).",
                R.drawable.castle, R.drawable.hawra,"Al Dhahirah"));


        places.add(new TouristPlace("Mount Al-Khatim and its ruins (Yanqul State)", "Cultural Sites", 23.6500, 56.8500,
                "Mount Al-Khatim in Yanqul is home to ancient ruins and archaeological remains. "
                        + "It showcases Oman’s early civilization with stone structures and defensive walls. "
                        + "The ruins include watchtowers and foundations of old settlements, highlighting the area’s strategic importance. "
                        + "Visitors can hike to the ruins, enjoy panoramic views of the surrounding valleys, and study the architectural techniques used by early Omani builders. "
                        + "Entry: Free. Open 24 hours (Outdoor site).",
                R.drawable.castle, R.drawable.khatim,"Al Dhahirah"));


        places.add(new TouristPlace("Al-Waqbah village (Yanqul province)", "Cultural Sites", 23.6200, 56.8200,
                "Al-Waqbah is a traditional village in Yanqul province, known for its old houses, falaj irrigation system, and cultural heritage. "
                        + "The village preserves authentic Omani rural life, with mud-brick houses and narrow alleys. "
                        + "Visitors can walk through the village, see traditional farming practices, and experience the falaj system that has sustained agriculture for centuries. "
                        + "The site offers a glimpse into Oman’s living heritage and community traditions. "
                        + "Entry: Free. Open 24 hours (Village visit).",
                R.drawable.castle, R.drawable.waqbah,"Al Dhahirah"));


        places.add(new TouristPlace("Al-Salif Fort", "Cultural Sites", 23.7500, 56.9000,
                "Al-Salif Fort is a historic defensive structure built to protect trade routes. "
                        + "It features watchtowers, thick walls, and traditional Omani architecture. "
                        + "The fort played a vital role in safeguarding caravans and merchants passing through the region. "
                        + "Visitors can explore its courtyards, climb its towers, and learn about its role in regional defense and governance. "
                        + "Entry: Paid - 3 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.saliif,"Al Dhahirah"));


        places.add(new TouristPlace("Al-Aynayn Castle", "Cultural Sites", 23.7700, 56.9500,
                "Al-Aynayn Castle is a cultural landmark in Yanqul, showcasing Omani fortification style. "
                        + "It served as a residence for local rulers and now stands as a heritage site. "
                        + "The castle includes living quarters, storage rooms, and defensive towers. "
                        + "Visitors can explore its gates, exhibition halls, and learn about the daily life of rulers and soldiers who once lived there. "
                        + "Entry: Paid - 3 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.aynayn,"Al Dhahirah"));


        places.add(new TouristPlace("Bat Archaeological Site", "Cultural Sites", 23.2500, 56.7500,
                "The Bat Archaeological Site is a UNESCO World Heritage Site in Oman. "
                        + "It is famous for its Bronze Age tombs, stone towers, and ancient settlements dating back over 4,000 years. "
                        + "The site is part of the Land of Frankincense and highlights Oman’s prehistoric civilization. "
                        + "Visitors can explore the ruins, learn about burial practices, and study the unique beehive-shaped tombs that make Bat globally significant. "
                        + "Entry: Paid - 5 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.bat,"Al Dhahirah"));


        places.add(new TouristPlace("Khasab Fort", "Cultural Sites", 26.1975, 56.2475,
                "Khasab Fort in Musandam was built by the Portuguese in the 17th century and later renovated by Omanis. "
                        + "It houses exhibits of traditional boats, weapons, and regional heritage. "
                        + "Visitors can explore its towers, museum halls, and learn about Musandam’s history. "
                        + "Entry: Paid - 5 OMR. Opening hours: Sat-Thu 8:00 AM - 6:00 PM (Closed on Friday).",
                R.drawable.castle, R.drawable.khasabfort, "Musandam"));


        places.add(new TouristPlace("Al-Khandaq Fort", "Cultural Sites",  24.2520, 55.8010,
                "Al-Khandaq Fort in Al-Buraimi is a historic defensive structure surrounded by a moat. "
                        + "It reflects traditional Omani military architecture and played a key role in protecting trade routes. "
                        + "Visitors can explore its thick walls, watchtowers, and learn about Al-Buraimi’s heritage. "
                        + "Entry: Paid - 3 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.khandaqfort, "Al Buraymi"));


        places.add(new TouristPlace("Hafit Tombs", "Cultural Sites",  24.2000, 55.8050,
                "The Hafit Tombs near Al-Buraimi are part of Oman’s UNESCO World Heritage sites. "
                        + "Dating back over 5,000 years, they showcase Bronze Age burial practices. "
                        + "Visitors can hike the area, explore ancient stone tombs, and enjoy views of Jebel Hafit. "
                        + "Entry: Free. Open 24 hours (Outdoor archaeological site).",
                R.drawable.castle, R.drawable.hafittombs,"Al Buraymi"));


        places.add(new TouristPlace("Falaj Al-Sa'arani", "Cultural Sites",  24.2500, 55.8000,
                "Falaj Al-Sa'arani in Al-Buraimi is a traditional irrigation system that has sustained agriculture for centuries. "
                        + "It highlights Oman’s ingenuity in water management. "
                        + "Visitors can walk along the falaj channels and see how local farms still depend on this heritage system. "
                        + "Entry: Free. Open 24 hours (Outdoor site).",
                R.drawable.castle, R.drawable.falaj,"Al Buraymi"));


        places.add(new TouristPlace("Harat Hamasa", "Cultural Sites", 24.2485, 55.7990,
                "Harat Hamasa in Al-Buraimi is a historic neighborhood with traditional mud-brick houses and narrow alleys. "
                        + "It reflects authentic Omani architecture and lifestyle. "
                        + "Visitors can explore old homes, mosques, and markets, experiencing the living heritage of the region. "
                        + "Entry: Free. Open 24 hours (Outdoor village visit).",
                R.drawable.castle, R.drawable.hamasa,"Al Buraymi"));


        places.add(new TouristPlace("Sohar Fort", "Cultural Sites", 24.3400, 56.7300,
                "Sohar Fort is one of Oman’s most important historical landmarks. "
                        + "Built in the 13th century, it served as a defensive stronghold and administrative center. "
                        + "Visitors can explore its museum, towers, and learn about Sohar’s role in maritime trade. "
                        + "Entry: Paid - 5 OMR. Opening hours: Sat-Thu 8:00 AM - 6:00 PM (Closed on Friday).",
                R.drawable.castle, R.drawable.soharfort, "North Batinah"));


        places.add(new TouristPlace("Saham Fort", "Cultural Sites", 24.1700, 56.8900,
                "Saham Fort in North Batinah is a coastal fort overlooking the sea. "
                        + "It showcases traditional Omani defensive architecture and offers views of fishing villages. "
                        + "Visitors can explore its towers, courtyards, and learn about Saham’s history. "
                        + "Entry: Paid - 3 OMR. Opening hours: 8:00 AM - 6:00 PM (Daily).",
                R.drawable.castle, R.drawable.sahamfort, "North Batinah"));

// Natural Sites
        places.add(new TouristPlace("Jebel Akhdar", "Natural Sites", 23.1329, 57.6276,
                "Known as the Green Mountain, Jebel Akhdar is famous for its terraced farms, rose plantations, and cool climate. "
                        + "It is part of the Al Hajar mountain range and offers breathtaking hiking trails. "
                        + "The area is also known for pomegranate and apricot orchards, and traditional rose water production. "
                        + "Visitors enjoy panoramic views, eco-tourism, and cultural villages. "
                        + "Entry: Paid (4WD permit required) - 5 OMR per vehicle. Opening hours: 6:00 AM - 6:00 PM (Daily).",
                R.drawable.natural1, R.drawable.jebelakhdar,"Al Dakhiliyah"));

        places.add(new TouristPlace("Wadi Shab", "Natural Sites", 22.8389, 59.2469,
                "A spectacular valley famous for waterfalls, turquoise pools, and hidden caves. "
                        + "It is one of Oman’s most popular trekking destinations, combining natural beauty with adventure. "
                        + "Visitors can swim in freshwater pools, explore caves with waterfalls inside, and enjoy lush greenery. "
                        + "The wadi is also home to traditional farming communities. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best visited during daylight).",
                R.drawable.natural1, R.drawable.wadishab,"North Sharqiyah"));

        places.add(new TouristPlace("Wadi Bani Khalid", "Natural Sites", 22.6196, 59.0935,
                "One of the most beautiful valleys in Oman’s Eastern Region. "
                        + "It is famous for its crystal-clear pools surrounded by palm trees and dramatic rock formations. "
                        + "The wadi is a popular picnic spot, offering swimming areas and shaded resting places. "
                        + "Nearby caves add to the adventure for explorers. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best visited 7:00 AM - 6:00 PM).",
                R.drawable.natural1, R.drawable.wadikhalid,"North Sharqiyah"));

        places.add(new TouristPlace("Bimmah Sinkhole", "Natural Sites", 23.0362, 59.0718,
                "A stunning natural sinkhole formed by limestone collapse, filled with turquoise water. "
                        + "Local legends suggest it was created by a meteor strike, giving it cultural significance. "
                        + "It is a popular swimming destination and part of the Hawiyat Najm Park. "
                        + "The site combines geological wonder with folklore. "
                        + "Entry: Free. Opening hours: 8:00 AM - 8:00 PM (Daily).",
                R.drawable.natural1, R.drawable.bimmah,"North Sharqiyah"));

        places.add(new TouristPlace("Arabian Oryx Sanctuary", "Natural Sites", 20.5850, 56.0920,
                "The Arabian Oryx Sanctuary is a UNESCO-recognized reserve located in central Oman. "
                        + "It is home to the Arabian Oryx, gazelles, and other desert wildlife that thrive in the arid environment. "
                        + "The sanctuary plays a vital role in conservation, protecting endangered species and restoring populations once thought extinct. "
                        + "Visitors can join guided tours to learn about Omani efforts in wildlife preservation, explore desert landscapes, and observe animals in their natural habitat. "
                        + "The area also showcases traditional Bedouin culture and offers opportunities for eco-tourism. "
                        + "Entry: Paid (Guided tour) - Contact Ministry of Environment for fees. Opening hours: 7:00 AM - 5:00 PM.",
                R.drawable.natural1, R.drawable.arabian,"Al Wusta"));

        places.add(new TouristPlace("Sugar Dunes - Al Khaluf", "Natural Sites", 20.5000, 57.2500,
                "The Sugar Dunes of Al Khaluf are famous for their dazzling white sand dunes stretching along the Arabian Sea. "
                        + "This unique destination combines desert and coastal scenery, creating a surreal landscape perfect for camping and photography. "
                        + "The dunes are popular for sand-boarding, off-road driving, and stargazing at night under clear skies. "
                        + "Visitors can enjoy the contrast of turquoise waters meeting pristine dunes, making it one of Oman’s hidden gems. "
                        + "The area is remote and peaceful, ideal for adventure seekers and nature lovers. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.natural1, R.drawable.sugar,"Al Wusta"));

        places.add(new TouristPlace("Rock Garden of Duqm", "Natural Sites", 19.7000, 57.7000,
                "The Rock Garden of Duqm is a natural open-air museum featuring bizarre limestone and sandstone formations. "
                        + "Shaped by wind and water over millions of years, the rocks resemble sculptures and abstract art. "
                        + "It is a geological wonder that attracts scientists, photographers, and tourists alike. "
                        + "Visitors can walk among the formations, explore the desert surroundings, and learn about Oman’s geological history. "
                        + "The site is especially beautiful at sunrise and sunset when the rocks glow in golden hues, offering a magical experience. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.natural1, R.drawable.rock,"Al Wusta"));

        places.add(new TouristPlace("Wadi Darbat", "Natural Sites", 17.1500, 54.4500,
                "Wadi Darbat in Salalah is a lush valley famous for its seasonal waterfalls, flowing rivers, and green landscapes during the Khareef season. "
                        + "Visitors can enjoy boat rides on the lake, picnics under the shade of trees, and hikes through scenic trails. "
                        + "The valley is home to camels, cattle, and migratory birds, making it a unique blend of nature and culture. "
                        + "Nearby caves and mountains add adventure opportunities, while the cool climate makes it a perfect escape in summer. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during Khareef season).",
                R.drawable.natural1, R.drawable.wadidarbat,"Dhofar"));

        places.add(new TouristPlace("Ayn Razat", "Natural Sites", 17.1000, 54.2000,
                "Ayn Razat is a natural spring and garden located near Salalah. "
                        + "It is famous for its flowing water, lush greenery, and landscaped gardens. "
                        + "Visitors can enjoy walking paths, shaded areas, and picnic spots surrounded by mountains. "
                        + "The site is especially popular during Khareef when the gardens bloom with vibrant colors, offering a peaceful retreat. "
                        + "Entry: Free. Opening hours: 8:00 AM - 8:00 PM (Daily).",
                R.drawable.natural1, R.drawable.aynrazat,"Dhofar"));

        places.add(new TouristPlace("Ras Al Jinz Turtle Reserve", "Natural Sites", 22.3500, 59.8000,
                "Ras Al Jinz is a world-famous turtle reserve located in Al Sharqiyah. "
                        + "It is the only place in Oman where visitors can witness green turtles nesting on the beach. "
                        + "Guided tours allow tourists to observe turtles laying eggs and baby hatchlings making their way to the sea. "
                        + "The reserve also has a museum and eco-lodge, making it a unique blend of conservation and tourism. "
                        + "Entry: Paid - 5 OMR (Night turtle watching tour). Opening hours: Tours at 8:30 PM & 9:30 PM (Booking required).",
                R.drawable.natural1, R.drawable.rasaljinz,"South Sharqiyah"));

        places.add(new TouristPlace("Wetland Reserve", "Natural Sites", 21.5000, 58.5000,
                "The Wetland Reserve in Al Wusta is one of Oman’s most important ecological areas, recognized under the Ramsar Convention. "
                        + "It covers vast lagoons, mangrove forests, and salt flats that serve as a sanctuary for migratory birds. "
                        + "Over 500,000 birds visit annually, including flamingos, herons, and rare species such as the osprey. "
                        + "The reserve also supports marine life like turtles, dolphins, and fish nurseries. "
                        + "Visitors can join eco-tours, enjoy birdwatching platforms, and explore educational trails highlighting Oman’s conservation efforts. "
                        + "Entry: Free / Guided tours available. Opening hours: 7:00 AM - 5:00 PM.",
                R.drawable.natural1, R.drawable.wetland,"Al Wusta"));

        places.add(new TouristPlace("Pink Lakes", "Natural Sites", 20.8000, 57.9000,
                "The Pink Lakes are seasonal saltwater lagoons located along Oman’s coast, especially near Al Wusta and Al Sharqiyah. "
                        + "Their striking pink color is caused by high salinity and the presence of algae such as Dunaliella salina. "
                        + "These lakes are a rare geological phenomenon, attracting scientists, photographers, and tourists. "
                        + "Visitors can enjoy breathtaking views, learn about the unique ecosystem, and witness migratory birds feeding in the area. "
                        + "The lakes are best visited during cooler months when the colors are most vibrant. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.natural1, R.drawable.pinklakes,"Al Wusta"));

        places.add(new TouristPlace("Haima Desert Sands", "Natural Sites", 19.9500, 56.2500,
                "Haima Desert Sands in Al Wusta are vast golden dunes stretching endlessly across the horizon. "
                        + "The area is known for its Bedouin heritage, camel caravans, and traditional desert life. "
                        + "Visitors can experience desert camping, camel rides, and stargazing under crystal-clear skies. "
                        + "The sands are also home to unique desert wildlife such as gazelles and foxes. "
                        + "Adventure seekers can enjoy off-road driving and photography of the dramatic landscapes. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.natural1, R.drawable.haima,"Al Wusta"));

        places.add(new TouristPlace("Empty Quarter Sands", "Natural Sites", 18.5000, 55.0000,
                "The Empty Quarter (Rub’ al Khali) is the largest continuous sand desert in the world, covering parts of Oman, Saudi Arabia, and the UAE. "
                        + "It is famous for its towering dunes, some reaching heights of over 250 meters, and its endless horizons. "
                        + "The desert holds historical significance as ancient trade routes once crossed its vast expanse. "
                        + "Visitors can join guided desert expeditions, enjoy off-road driving, and witness breathtaking sunsets over the dunes. "
                        + "It is a destination for explorers seeking solitude, adventure, and the raw beauty of untouched desert landscapes. "
                        + "Entry: Free (Guided tours recommended). Opening hours: Open 24 hours.",
                R.drawable.natural1, R.drawable.emptyquarter,"Dhofar"));



// Beach Sites
        places.add(new TouristPlace("Mutrah Corniche", "Beach Sites", 23.6204, 58.5663,
                "The most famous waterfront in Muscat, stretching along the harbor with views of traditional dhows and mountains. "
                        + "It is lined with cafes, souqs, and historic buildings. "
                        + "Visitors can enjoy sunset walks, seafood restaurants, and the vibrant Mutrah Souq nearby. "
                        + "The Corniche is a blend of modern leisure and traditional culture. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.mutrahcorniche,"Muscat"));

        places.add(new TouristPlace("Musandam Fjords", "Beach Sites", 26.0695, 56.3062,
                "Known as the Norway of Arabia, the Musandam Fjords are famous for dramatic cliffs and crystal-clear waters. "
                        + "Visitors can enjoy dhow cruises, dolphin watching, snorkeling, and diving. "
                        + "The fjords are rich in marine biodiversity and offer breathtaking scenery. "
                        + "It is a top destination for eco-tourism and adventure seekers. "
                        + "Entry: Paid (Dhow tour) - 15-25 OMR per person. Opening hours: Tours available from 8:00 AM - 5:00 PM.",
                R.drawable.ship, R.drawable.musandamfjords,"Musandam"));

        places.add(new TouristPlace("Daymaniyat Islands", "Beach Sites", 23.8556, 58.0881,
                "A UNESCO-protected marine nature reserve. "
                        + "The islands are home to coral reefs, nesting turtles, and diverse marine life. "
                        + "They are popular for snorkeling, diving, and eco-tourism. "
                        + "The reserve plays a vital role in marine conservation in Oman. "
                        + "Entry: Paid (Boat trip) - Approximately 20-30 OMR per person. Opening hours: Day trips usually 8:00 AM - 4:00 PM.",
                R.drawable.ship, R.drawable.daymaniyat1,"South Batinah"));

        places.add(new TouristPlace("Al Mughsail Beach", "Beach Sites", 16.9390, 53.7740,
                "Al Mughsail Beach in Salalah is one of Oman’s most iconic coastal destinations. "
                        + "It is famous for its dramatic blowholes that shoot seawater high into the air, especially during the Khareef (monsoon) season. "
                        + "The beach stretches for several kilometers with soft white sand and turquoise waters, surrounded by towering limestone cliffs. "
                        + "Nearby, Marneef Cave offers shaded viewpoints overlooking the Arabian Sea. "
                        + "Visitors can enjoy walking along the corniche, picnicking, photography, and watching the powerful waves crash against the rocks. "
                        + "The area is also home to migratory birds and provides breathtaking sunset views, making it a perfect blend of adventure and relaxation. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.mughsail,"Dhofar"));

        places.add(new TouristPlace("Masirah Island", "Beach Sites", 20.6000, 58.9000,
                "Masirah Island is Oman’s largest island, located off the coast of Al Wusta. "
                        + "It is famous for its pristine beaches, turquoise waters, and diverse marine life. "
                        + "Visitors can enjoy kitesurfing, diving, and turtle watching, as the island hosts four species of nesting turtles. "
                        + "The island is also home to migratory birds, making it a paradise for eco-tourism and adventure seekers. "
                        + "Entry: Free (Ferry ticket separate). Open 24 hours.",
                R.drawable.ship, R.drawable.masirahisland,"Al Wusta"));

        places.add(new TouristPlace("Al Hallaniyat Islands", "Beach Sites", 17.5000, 56.0000,
                "The Al Hallaniyat Islands, located off the coast of Dhofar but accessible from Al Wusta, are famous for their rich marine biodiversity. "
                        + "They are a prime destination for diving, offering encounters with dolphins, whales, and colorful coral reefs. "
                        + "Visitors can enjoy boat trips, fishing, and underwater exploration, making them one of Oman’s most adventurous island experiences. "
                        + "Entry: Paid (Boat & diving tour) - 30-50 OMR per person. Opening hours: Day tours from 7:00 AM.",
                R.drawable.ship, R.drawable.hallaniyatislands,"Dhofar"));

        places.add(new TouristPlace("Bar Al Hikman", "Beach Sites", 20.5000, 58.0000,
                "Bar Al Hikman in Al Wusta is a remote paradise where the desert meets the sea. "
                        + "It is famous for shallow turquoise waters stretching for miles, flocks of flamingos, and fiery sunsets. "
                        + "Visitors can enjoy kayaking, birdwatching, and camping under the stars. "
                        + "The area is untouched, making it ideal for eco-tourism and off-grid adventures. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.barhikman,"Al Wusta"));

        places.add(new TouristPlace("Ras Madraka Beach", "Beach Sites", 19.7000, 57.7000,
                "Ras Madraka in Al Wusta is known for its desert cliffs plunging into the blue ocean. "
                        + "The beach offers cinematic scenery, strong winds, and quiet surroundings. "
                        + "It is perfect for 4x4 adventures, fishing, and camping. "
                        + "Few visitors come here, so it remains a hidden gem for solitude seekers. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.rasmadraka,"Al Wusta"));

        places.add(new TouristPlace("Tiwi Beach", "Beach Sites", 22.8000, 59.2000,
                "Tiwi Beach in Al Sharqiyah South is a local favorite with calm, clear waters and palm-lined shores. "
                        + "It is great for swimming, snorkeling, and sunset BBQs. "
                        + "Located just 10 minutes from Wadi Shab, visitors can combine beach relaxation with freshwater hiking adventures. "
                        + "The beach is easily accessible, making it a popular weekend escape. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.tiwibeach,"South Sharqiyah"));

        places.add(new TouristPlace("Khaluf Beach", "Beach Sites", 20.4000, 57.3000,
                "Khaluf Beach in Al Wusta is famous for its blinding white sands and rolling dunes known as the Sugar Dunes. "
                        + "It is a surreal landscape where flamingos can be spotted along the shore. "
                        + "Visitors enjoy camping, photography, and sunrise views that feel otherworldly. "
                        + "The area is remote, requiring a 4WD vehicle, but rewards adventurers with unforgettable scenery. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.khalufbeach,"Al Wusta"));

        places.add(new TouristPlace("Ras Al Jinz Beach", "Beach Sites", 22.3500, 59.8000,
                "Ras Al Jinz in Al Sharqiyah South is world-famous for its turtle nesting grounds. "
                        + "Thousands of green turtles come ashore between May and September to lay eggs. "
                        + "Visitors can join guided night tours to witness this magical event. "
                        + "The beach also offers pristine sands and eco-lodge facilities, making it a blend of conservation and tourism. "
                        + "Entry: Paid (Turtle watching tour) - 5 OMR. Tours at 8:30 PM & 9:30 PM (Booking required).",
                R.drawable.ship, R.drawable.rasaljinz,"South Sharqiyah"));

        places.add(new TouristPlace("Sibi Island", "Beach Sites", 26.2100, 56.2600,
                "Sibi Island in Musandam is a small island known for its pristine beaches and rich marine biodiversity. "
                        + "It is popular for snorkeling, diving, and fishing trips. "
                        + "Visitors can enjoy boat rides from Khasab and explore coral reefs teeming with colorful fish. "
                        + "Entry: Paid (Boat trip) - 15-25 OMR per person. Opening hours: Day tours from 8:00 AM.",
                R.drawable.ship, R.drawable.sibiisland, "Musandam"));

        places.add(new TouristPlace("Telegraph Island", "Beach Sites", 26.1970, 56.2470,
                "Telegraph Island in Musandam is a historic site once used by the British for a telegraph station in the 19th century. "
                        + "Surrounded by turquoise waters and dramatic fjords, it is now a popular stop for dhow cruises. "
                        + "Visitors can snorkel, swim, and explore the ruins of the old station, while enjoying breathtaking views of the Strait of Hormuz. "
                        + "Entry: Paid (Dhow cruise) - 15-25 OMR per person. Opening hours: Tours from 8:00 AM - 5:00 PM.",
                R.drawable.ship, R.drawable.telegraphisland, "Musandam"));

        places.add(new TouristPlace("Khor Najd", "Beach Sites",  26.2200, 56.2400,
                "Khor Najd is a secluded bay in Musandam, famous for its panoramic viewpoint overlooking the fjords. "
                        + "The area is ideal for camping, fishing, and photography, offering a peaceful escape surrounded by rugged mountains and calm waters. "
                        + "It is one of Musandam’s hidden gems, accessible by a steep mountain road. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.khornajd, "Musandam"));

        places.add(new TouristPlace("Strait of Hormuz", "Beach Sites", 26.0000, 56.2500,
                "The Strait of Hormuz is one of the world’s most strategic waterways, connecting the Arabian Gulf to the Indian Ocean. "
                        + "In Musandam, visitors can enjoy boat tours showcasing dramatic cliffs, dolphin watching, and views of international shipping lanes. "
                        + "It is a destination combining natural beauty with global significance. "
                        + "Entry: Paid (Boat tour) - 15-25 OMR per person. Opening hours: Tours from 8:00 AM - 5:00 PM.",
                R.drawable.ship, R.drawable.hormuz, "Musandam"));

        places.add(new TouristPlace("Sohar Beach", "Beach Sites", 26.0000, 56.2500,
                "Sohar Beach is a popular coastal destination in North Batinah. "
                        + "It offers long sandy shores, family picnic areas, and views of traditional fishing boats. "
                        + "Visitors can enjoy swimming, jogging along the corniche, and dining at nearby seafood restaurants. "
                        + "Entry: Free. Open 24 hours.",
                R.drawable.ship, R.drawable.soharbeach, "North Batinah"));


// Adventure Sites
        places.add(new TouristPlace("Jebel Shams", "Adventure Sites", 23.2376, 57.2649,
                "The highest peak in Oman, known as the Mountain of the Sun. "
                        + "It overlooks Wadi Ghul, often called the Grand Canyon of Arabia. "
                        + "The area is popular for trekking, camping, and stargazing. "
                        + "It offers challenging trails and breathtaking views for adventure lovers. "
                        + "Entry: Free (4WD required to reach the top). Opening hours: Open 24 hours (Best during daylight).",
                R.drawable.adventure1, R.drawable.jebelshams3,"Al Dakhiliyah"));

        places.add(new TouristPlace("Wadi Al Abyad", "Adventure Sites", 23.4105, 57.6669,
                "White Valley, named for its striking white rocks and flowing streams. "
                        + "It is ideal for off-road driving, hiking, and exploring natural pools. "
                        + "The wadi is surrounded by villages and offers a mix of adventure and cultural experiences. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best visited 7:00 AM - 6:00 PM).",
                R.drawable.adventure1, R.drawable.wadiabyad,"South Batinah"));

        places.add(new TouristPlace("Dolphin Watching - Muscat", "Adventure Sites", 23.5821, 58.6064,
                "Boat tours in Muscat offer opportunities to watch dolphins and sometimes whales. "
                        + "It is a family-friendly activity showcasing Oman’s rich marine biodiversity. "
                        + "Tours often include snorkeling stops and scenic views of Muscat’s coastline. "
                        + "Entry: Paid - 15-25 OMR per person. Tours usually depart from 8:00 AM - 4:00 PM.",
                R.drawable.adventure1, R.drawable.dolphin,"Muscat"));

        places.add(new TouristPlace("Jebel Samhan", "Adventure Sites", 17.2000, 54.8000,
                "Jebel Samhan is a mountain range in Dhofar known for its dramatic cliffs and breathtaking views of the Arabian Sea. "
                        + "It is a popular destination for trekking, wildlife spotting, and adventure tourism. "
                        + "The area is home to the endangered Arabian leopard, adding ecological importance. "
                        + "Visitors can enjoy panoramic viewpoints, rugged trails, and the cool climate, making it ideal for adventure seekers. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during daylight).",
                R.drawable.adventure1, R.drawable.jebelsamhan,"Dhofar"));

        places.add(new TouristPlace("Mirbat Diving", "Adventure Sites", 16.9900, 54.7000,
                "Mirbat is a coastal town in Dhofar famous for its diving and snorkeling spots. "
                        + "The underwater world here is rich with coral reefs, colorful fish, and occasional sightings of turtles and rays. "
                        + "It is a top destination for adventure seekers who enjoy marine exploration. "
                        + "Visitors can also explore the historic town of Mirbat, combining cultural heritage with adventure tourism. "
                        + "Entry: Paid (Diving tour) - 25-40 OMR per person. Opening hours: 8:00 AM - 5:00 PM.",
                R.drawable.adventure1, R.drawable.mirbatdiving,"Dhofar"));

        places.add(new TouristPlace("Ayn Athum Cave", "Adventure Sites", 17.1500, 54.6000,
                "Ayn Athum Cave is a natural limestone cave located near Salalah. "
                        + "It is surrounded by lush greenery during the Khareef season, making it a scenic adventure spot. "
                        + "Visitors can hike to the cave, explore its interior, and enjoy the cool atmosphere inside. "
                        + "The area is popular for photography, picnics, and nature walks, offering a mix of adventure and relaxation. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during Khareef season).",
                R.drawable.adventure1, R.drawable.aynathum,"Dhofar"));

        places.add(new TouristPlace("Ayn Khor Waterfall", "Adventure Sites", 17.2500, 54.3500,
                "Ayn Khor is a seasonal waterfall in Dhofar that becomes active during the Khareef season. "
                        + "Surrounded by mountains and greenery, it is a favorite spot for hikers and adventure lovers. "
                        + "Visitors can trek to the waterfall, enjoy the fresh air, and capture stunning views of cascading water. "
                        + "The site is less crowded, making it perfect for those seeking a peaceful adventure. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during Khareef season).",
                R.drawable.adventure1, R.drawable.aynkhor,"Dhofar"));

        places.add(new TouristPlace("Western Hajar Mountains", "Adventure Sites", 23.2000, 57.0000,
                "The Western Hajar Mountains are a rugged range offering dramatic cliffs, deep wadis, and scenic trails. "
                        + "They are part of the Al Hajar mountain range, known for their geological diversity and traditional villages nestled in valleys. "
                        + "It is a popular destination for trekking, rock climbing, and camping, with trails ranging from easy walks to challenging climbs. "
                        + "Visitors can enjoy panoramic views, spot wildlife such as mountain goats and falcons, and explore terraced farms growing pomegranates and roses. "
                        + "The region also preserves Omani heritage through ancient forts and falaj irrigation systems. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.adventure1, R.drawable.hajar,"Al Dakhiliyah"));

        places.add(new TouristPlace("Comb Mount", "Adventure Sites", 23.3000, 57.2000,
                "Comb Mount is a striking peak in Oman, named for its comb-like ridges that resemble the teeth of a comb. "
                        + "It is a destination for hikers and adventure seekers, offering challenging trails and breathtaking views of surrounding valleys. "
                        + "The area is rich in geological formations, showcasing unique rock layers shaped by millions of years of erosion. "
                        + "Visitors can enjoy photography, birdwatching, and exploring nearby villages that maintain traditional lifestyles. "
                        + "The mountain is also a popular spot for sunrise and sunset treks. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.adventure1, R.drawable.comb,"Al Dhahirah"));

        places.add(new TouristPlace("Wadi Dhank", "Adventure Sites", 23.6000, 56.5000,
                "Wadi Dhank is a hidden gem in Oman, known for its dramatic cliffs, flowing streams, and palm groves. "
                        + "It is ideal for hiking, off-road driving, and exploring traditional villages nearby. "
                        + "The wadi features natural pools perfect for swimming, shaded picnic spots, and ancient falaj systems that still irrigate farms. "
                        + "Visitors can discover caves, enjoy birdwatching, and experience authentic Omani hospitality in nearby communities. "
                        + "The area is especially beautiful during cooler months when water flows more abundantly. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.adventure1, R.drawable.dhank,"Al Dhahirah"));

        places.add(new TouristPlace("Flax Cave", "Adventure Sites", 23.4000, 56.6000,
                "Flax Cave is a natural limestone cave famous for its unique rock formations and cool interior. "
                        + "It is a destination for explorers and adventure lovers, offering opportunities for hiking and cave exploration. "
                        + "The cave is surrounded by scenic landscapes, making it perfect for photography and nature walks. "
                        + "Inside, visitors can see stalactites and stalagmites formed over thousands of years, adding geological significance. "
                        + "The area around the cave is also rich in biodiversity, with native plants and small wildlife inhabiting the rocky terrain. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.adventure1, R.drawable.flax,"Al Dhahirah"));

        places.add(new TouristPlace("Wadi Al-Jizi", "Adventure Sites", 24.2500, 56.7500,
                "Wadi Al-Jizi near Sohar is famous for its flowing streams, palm groves, and dramatic rock formations. "
                        + "It is ideal for hiking, off-road driving, and picnics. "
                        + "Visitors can explore natural pools, caves, and enjoy authentic Omani hospitality in nearby villages. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                R.drawable.adventure1, R.drawable.wadijizi,"North Batinah"));


    }
    private void loadPlacesFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("TouristPlaces", MODE_PRIVATE);
        String json = prefs.getString("places", null);

        if (json == null || json.isEmpty()) {
            return; // إذا ما فيه بيانات محفوظة، يطلع بدون خطأ
        }

        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<TouristPlace>>() {}.getType();
            List<TouristPlace> loadedPlaces = gson.fromJson(json, type);

            if (loadedPlaces != null) {
                places.clear();
                places.addAll(loadedPlaces);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading places", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlacesFromPrefs();
        if (mMap != null) {
            addMarkersToMap();
        }
    }
}




